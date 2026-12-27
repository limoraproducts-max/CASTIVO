package com.example.ai

import android.util.Log
import com.example.data.ArtistProfile
import com.example.data.CastingCall
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "CastivoAiMatcher"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class AiMatchRecommendation(
    val title: String,
    val subtitle: String,
    val matchScore: Int,
    val reasons: List<String>,
    val coachingTip: String,
)

data class AiMatchReport(
    val summary: String,
    val fairnessNote: String,
    val recommendations: List<AiMatchRecommendation>,
)

class CastivoAiMatcher {
    private val matchSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Brief overview of matching results"),
            "fairnessNote" to Schema.string(description = "Reminder that AI only assists discovery and never auto-rejects applicants"),
            "recommendations" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Name of talent or casting call"),
                        "subtitle" to Schema.string(description = "Role, category, or city"),
                        "matchScore" to Schema.integer(description = "Relevance score from 0 to 100"),
                        "reasons" to Schema.array(
                            items = Schema.string(),
                            description = "Specific skill, language, location, or experience match reasons"
                        ),
                        "coachingTip" to Schema.string(description = "Actionable next step for audition or casting review")
                    )
                ),
                description = "Ranked list of helpful recommendations"
            )
        )
    )

    private val systemPrompt = content {
        text(
            "You are Castivo's ethical casting and talent recommendation assistant for India's film, " +
                "TV, web series, and fashion industry. Match skills, languages, location, age eligibility, " +
                "experience, and availability strictly based on provided facts. Never fabricate fake casting " +
                "calls or fake people. Never recommend automatic rejection or discrimination."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = matchSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun analyzeMatch(
        queryBrief: String,
        artistProfiles: List<ArtistProfile>,
        castingCalls: List<CastingCall>,
        mode: String,
    ): AiMatchReport {
        val talentSummary = if (artistProfiles.isEmpty()) {
            "No public artist profiles are currently published in Firestore."
        } else {
            artistProfiles.take(15).joinToString("\n") { a ->
                "- ${a.displayName} (${a.category}, ${a.city}, ${a.state}) | Age: ${a.ageRange} | " +
                    "Lang: ${a.languages.joinToString(", ")} | Skills: ${a.skills.joinToString(", ")} | " +
                    "Exp: ${a.experienceYears}y | Avail: ${a.availability}"
            }
        }
        val callsSummary = if (castingCalls.isEmpty()) {
            "No open casting calls are currently published in Firestore."
        } else {
            castingCalls.take(15).joinToString("\n") { c ->
                "- ${c.projectName} — ${c.roleName} (${c.category}, ${c.locationCity}, ${c.locationState}) | " +
                    "Lang: ${c.languages.joinToString(", ")} | Age: ${c.ageRange} | Comp: ${c.paidType} ${c.compensationText} | " +
                    "Skills: ${c.requiredSkills.joinToString(", ")}"
            }
        }

        val prompt = buildString {
            appendLine("Mode: $mode")
            appendLine("User Casting / Career Brief: $queryBrief")
            appendLine()
            appendLine("Published Public Artist Profiles:")
            appendLine(talentSummary)
            appendLine()
            appendLine("Published Open Casting Calls:")
            appendLine(callsSummary)
            appendLine()
            appendLine(
                "Return transparent match recommendations grounded ONLY in the records above. " +
                    "If no records match or lists are empty, explain clearly what profile/casting details " +
                    "to add and include 1-2 preparation coaching recommendations."
            )
        }

        val rawJson = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            error("AI Matcher returned an empty response. Please try again.")
        }

        val json = JSONObject(rawJson)
        val recsArray = json.optJSONArray("recommendations")
        val items = buildList {
            if (recsArray != null) {
                for (i in 0 until recsArray.length()) {
                    val obj = recsArray.getJSONObject(i)
                    val reasonsArr = obj.optJSONArray("reasons")
                    val reasons = buildList {
                        if (reasonsArr != null) {
                            for (j in 0 until reasonsArr.length()) {
                                add(reasonsArr.getString(j))
                            }
                        }
                    }
                    add(
                        AiMatchRecommendation(
                            title = obj.optString("title", "Recommendation"),
                            subtitle = obj.optString("subtitle", ""),
                            matchScore = obj.optInt("matchScore", 0).coerceIn(0, 100),
                            reasons = reasons,
                            coachingTip = obj.optString("coachingTip", ""),
                        )
                    )
                }
            }
        }

        return AiMatchReport(
            summary = json.optString("summary", "Matching complete."),
            fairnessNote = json.optString(
                "fairnessNote",
                "AI recommendations assist discovery only and never automatically reject applicants."
            ),
            recommendations = items,
        )
    }
}
