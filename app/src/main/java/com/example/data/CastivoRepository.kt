package com.example.data

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.abs

class CastivoRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing Castivo.")

    fun generateCastivoId(uid: String): String {
        val hash = abs(uid.hashCode()).toString().padStart(6, '0').take(6)
        return "CST-$hash"
    }

    private fun isFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private fun <T> Flow<T>.logStreamErrors(
        uid: String,
        op: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val fsError = isFirestoreError(error)
        if (fsError == null && error is CancellationException) throw error
        val ex = fsError ?: (error as? Exception)
        if (ex != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(ex, op, path)
        }
        throw error
    }

    // ─── User Account ───
    fun observeUserAccount(uid: String): Flow<UserAccount?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logStreamErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun saveUserAccountOnboarding(
        fullName: String,
        phone: String,
        role: String,
        preferredLanguage: String,
        state: String,
        district: String,
        city: String,
        minorAccount: Boolean,
        guardianConsent: Boolean,
        termsAccepted: Boolean,
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val email = auth.currentUser?.email.orEmpty()
            val safeRole = if (role == "RECRUITER") "RECRUITER" else "TALENT"
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "castivoId" to generateCastivoId(uid),
                    "fullName" to fullName.trim().take(100).ifBlank { "Castivo Member" },
                    "email" to email.take(160),
                    "phone" to phone.trim().take(20),
                    "role" to safeRole,
                    "preferredLanguage" to preferredLanguage,
                    "state" to state.trim().take(80),
                    "district" to district.trim().take(80),
                    "city" to city.trim().take(80),
                    "onboardingComplete" to true,
                    "termsAccepted" to termsAccepted,
                    "minorAccount" to minorAccount,
                    "guardianConsent" to guardianConsent,
                    "membershipTier" to "FREE",
                    "accountStatus" to "ACTIVE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "fullName" to fullName.trim().take(100).ifBlank { "Castivo Member" },
                    "phone" to phone.trim().take(20),
                    "role" to safeRole,
                    "preferredLanguage" to preferredLanguage,
                    "state" to state.trim().take(80),
                    "district" to district.trim().take(80),
                    "city" to city.trim().take(80),
                    "onboardingComplete" to true,
                    "termsAccepted" to termsAccepted,
                    "minorAccount" to minorAccount,
                    "guardianConsent" to guardianConsent,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredLanguage(languageCode: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                docRef.update(
                    mapOf(
                        "preferredLanguage" to languageCode,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun requestAccountDeletion(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            docRef.update(
                mapOf(
                    "accountStatus" to "DELETION_REQUESTED",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ─── Artist Profiles ───
    fun observeMyArtistProfile(uid: String): Flow<ArtistProfile?> = flow {
        val path = "artistProfiles/$uid"
        emitAll(
            db.collection("artistProfiles").document(uid)
                .snapshots()
                .map { it.toObject(ArtistProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logStreamErrors(uid, OperationType.GET, path)
        )
    }

    fun observePublicArtistProfiles(uid: String): Flow<List<ArtistProfile>> = flow {
        val path = "artistProfiles"
        emitAll(
            db.collection(path)
                .whereEqualTo("publicProfile", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ArtistProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .logStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveArtistProfile(profile: ArtistProfile): Result<Unit> {
        var path = "artistProfiles/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("artistProfiles").document(uid)
            path = docRef.path
            val completeness = computeCompleteness(profile)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "castivoId" to profile.castivoId.ifBlank { generateCastivoId(uid) },
                    "displayName" to profile.displayName.trim().take(100).ifBlank { "Castivo Artist" },
                    "headline" to profile.headline.trim().take(160),
                    "category" to profile.category.trim().take(60).ifBlank { "Actor" },
                    "ageRange" to profile.ageRange.trim().take(30),
                    "heightCm" to profile.heightCm.coerceIn(0L, 260L),
                    "gender" to profile.gender.trim().take(40),
                    "city" to profile.city.trim().take(80).ifBlank { "Mumbai" },
                    "state" to profile.state.trim().take(80).ifBlank { "Maharashtra" },
                    "languages" to profile.languages.take(10),
                    "experienceYears" to profile.experienceYears.coerceIn(0L, 80L),
                    "skills" to profile.skills.take(20),
                    "specialTalents" to profile.specialTalents.trim().take(300),
                    "availability" to profile.availability.trim().take(60).ifBlank { "Available" },
                    "preferredLocations" to profile.preferredLocations.trim().take(160),
                    "previousProjects" to profile.previousProjects.trim().take(500),
                    "education" to profile.education.trim().take(300),
                    "bio" to profile.bio.trim().take(600),
                    "introVideoLink" to profile.introVideoLink.trim().take(300),
                    "publicProfile" to profile.publicProfile,
                    "hideSensitiveInfo" to profile.hideSensitiveInfo,
                    "verifiedBadge" to false,
                    "minorAccount" to profile.minorAccount,
                    "profileCompleteness" to completeness,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "displayName" to profile.displayName.trim().take(100).ifBlank { "Castivo Artist" },
                    "headline" to profile.headline.trim().take(160),
                    "category" to profile.category.trim().take(60).ifBlank { "Actor" },
                    "ageRange" to profile.ageRange.trim().take(30),
                    "heightCm" to profile.heightCm.coerceIn(0L, 260L),
                    "gender" to profile.gender.trim().take(40),
                    "city" to profile.city.trim().take(80).ifBlank { "Mumbai" },
                    "state" to profile.state.trim().take(80).ifBlank { "Maharashtra" },
                    "languages" to profile.languages.take(10),
                    "experienceYears" to profile.experienceYears.coerceIn(0L, 80L),
                    "skills" to profile.skills.take(20),
                    "specialTalents" to profile.specialTalents.trim().take(300),
                    "availability" to profile.availability.trim().take(60).ifBlank { "Available" },
                    "preferredLocations" to profile.preferredLocations.trim().take(160),
                    "previousProjects" to profile.previousProjects.trim().take(500),
                    "education" to profile.education.trim().take(300),
                    "bio" to profile.bio.trim().take(600),
                    "introVideoLink" to profile.introVideoLink.trim().take(300),
                    "publicProfile" to profile.publicProfile,
                    "hideSensitiveInfo" to profile.hideSensitiveInfo,
                    "minorAccount" to profile.minorAccount,
                    "profileCompleteness" to completeness,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun computeCompleteness(p: ArtistProfile): Long {
        var score = 0
        if (p.displayName.isNotBlank()) score += 15
        if (p.headline.isNotBlank()) score += 10
        if (p.category.isNotBlank()) score += 10
        if (p.city.isNotBlank() && p.state.isNotBlank()) score += 10
        if (p.languages.isNotEmpty()) score += 10
        if (p.skills.isNotEmpty()) score += 10
        if (p.bio.isNotBlank()) score += 15
        if (p.previousProjects.isNotBlank() || p.education.isNotBlank()) score += 10
        if (p.introVideoLink.isNotBlank()) score += 10
        return score.coerceIn(0, 100).toLong()
    }

    // ─── Recruiter Profiles ───
    fun observeMyRecruiterProfile(uid: String): Flow<RecruiterProfile?> = flow {
        val path = "recruiterProfiles/$uid"
        emitAll(
            db.collection("recruiterProfiles").document(uid)
                .snapshots()
                .map { it.toObject(RecruiterProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logStreamErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun saveRecruiterProfile(profile: RecruiterProfile): Result<Unit> {
        var path = "recruiterProfiles/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("recruiterProfiles").document(uid)
            path = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "companyName" to profile.companyName.trim().take(120).ifBlank { "Independent Casting" },
                    "category" to profile.category.trim().take(60).ifBlank { "Casting Director" },
                    "city" to profile.city.trim().take(80).ifBlank { "Mumbai" },
                    "state" to profile.state.trim().take(80).ifBlank { "Maharashtra" },
                    "website" to profile.website.trim().take(200),
                    "about" to profile.about.trim().take(600),
                    "verifiedBadge" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "companyName" to profile.companyName.trim().take(120).ifBlank { "Independent Casting" },
                        "category" to profile.category.trim().take(60).ifBlank { "Casting Director" },
                        "city" to profile.city.trim().take(80).ifBlank { "Mumbai" },
                        "state" to profile.state.trim().take(80).ifBlank { "Maharashtra" },
                        "website" to profile.website.trim().take(200),
                        "about" to profile.about.trim().take(600),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // ─── Casting Calls ───
    fun observeOpenCastingCalls(uid: String): Flow<List<CastingCall>> = flow {
        val path = "castingCalls"
        emitAll(
            db.collection(path)
                .whereEqualTo("status", "OPEN")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CastingCall::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logStreamErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeMyCastingCalls(uid: String): Flow<List<CastingCall>> = flow {
        val path = "castingCalls"
        emitAll(
            db.collection(path)
                .whereEqualTo("recruiterId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CastingCall::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun publishCastingCall(call: CastingCall): Result<String> {
        var path = "castingCalls"
        return try {
            val uid = requireUserId()
            require(call.projectName.trim().length >= 2) { "Project name must be at least 2 characters." }
            require(call.roleName.trim().length >= 2) { "Role name must be at least 2 characters." }
            require(call.roleDescription.trim().length >= 5) { "Please add a role description (min 5 chars)." }
            val docRef = db.collection("castingCalls").document()
            path = docRef.path
            val payload = mapOf(
                "recruiterId" to uid,
                "projectName" to call.projectName.trim().take(140),
                "productionCompany" to call.productionCompany.trim().take(120).ifBlank { "Independent Production" },
                "roleName" to call.roleName.trim().take(100),
                "roleDescription" to call.roleDescription.trim().take(1500),
                "category" to call.category.trim().take(60).ifBlank { "Film Casting" },
                "requiredSkills" to call.requiredSkills.take(15),
                "ageRange" to call.ageRange.trim().take(40),
                "genderRequirement" to call.genderRequirement.trim().take(40),
                "languages" to call.languages.take(10),
                "locationCity" to call.locationCity.trim().take(80).ifBlank { "Mumbai" },
                "locationState" to call.locationState.trim().take(80).ifBlank { "Maharashtra" },
                "compensationText" to call.compensationText.trim().take(100),
                "paidType" to if (call.paidType in listOf("PAID", "UNPAID", "REVENUE_SHARE")) call.paidType else "PAID",
                "experienceLevel" to call.experienceLevel.trim().take(60),
                "auditionType" to if (call.auditionType in listOf("SELF_TAPE", "IN_PERSON", "ONLINE_LIVE")) call.auditionType else "SELF_TAPE",
                "deadlineText" to call.deadlineText.trim().take(60),
                "shootingSchedule" to call.shootingSchedule.trim().take(160),
                "contactInstructions" to call.contactInstructions.trim().take(300),
                "scriptSnippet" to call.scriptSnippet.trim().take(1000),
                "fresherFriendly" to call.fresherFriendly,
                "recruiterVerified" to false,
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ─── Applications ───
    fun observeMyApplications(uid: String): Flow<List<CastingApplication>> = flow {
        val path = "applications"
        emitAll(
            db.collection(path)
                .whereEqualTo("applicantId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CastingApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logStreamErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeRecruiterApplications(uid: String): Flow<List<CastingApplication>> = flow {
        val path = "applications"
        emitAll(
            db.collection(path)
                .whereEqualTo("recruiterId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CastingApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun submitApplication(
        castingCall: CastingCall,
        applicantName: String,
        applicantCastivoId: String,
        auditionNote: String,
        auditionLink: String,
    ): Result<Unit> {
        var path = "applications"
        return try {
            val uid = requireUserId()
            require(castingCall.id.isNotBlank()) { "Invalid casting call ID." }
            val docId = "${castingCall.id}_$uid".take(120)
            val docRef = db.collection("applications").document(docId)
            path = docRef.path
            val payload = mapOf(
                "castingCallId" to castingCall.id,
                "projectName" to castingCall.projectName.take(140),
                "roleName" to castingCall.roleName.take(100),
                "applicantId" to uid,
                "applicantName" to applicantName.trim().take(100).ifBlank { "Castivo Artist" },
                "applicantCastivoId" to applicantCastivoId.take(32),
                "recruiterId" to castingCall.recruiterId,
                "auditionNote" to auditionNote.trim().take(600),
                "auditionLink" to auditionLink.trim().take(300),
                "status" to "SUBMITTED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateApplicationStatus(appId: String, newStatus: String): Result<Unit> {
        var path = "applications/$appId"
        return try {
            requireUserId()
            val docRef = db.collection("applications").document(appId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ─── Bookmarks ───
    fun observeBookmarks(uid: String): Flow<List<BookmarkItem>> = flow {
        val path = "bookmarks/$uid/items"
        emitAll(
            db.collection("bookmarks").document(uid).collection("items")
                .snapshots()
                .map { snap -> snap.toObjects(BookmarkItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun toggleBookmark(call: CastingCall, isCurrentlySaved: Boolean): Result<Unit> {
        var path = "bookmarks"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("bookmarks").document(uid).collection("items").document(call.id)
            path = docRef.path
            if (isCurrentlySaved) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "castingCallId" to call.id,
                        "projectName" to call.projectName.take(140),
                        "roleName" to call.roleName.take(100),
                        "locationCity" to call.locationCity.take(80),
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // ─── Audition Room ───
    fun observeMyAuditions(uid: String): Flow<List<AuditionRecord>> = flow {
        val path = "auditions"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AuditionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveAuditionRecord(
        title: String,
        scriptTitle: String,
        dialogueText: String,
        videoLabel: String,
        privateLink: String,
        description: String,
    ): Result<Unit> {
        var path = "auditions"
        return try {
            val uid = requireUserId()
            require(title.trim().length >= 2) { "Please enter an audition title." }
            val docRef = db.collection("auditions").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to title.trim().take(120),
                    "scriptTitle" to scriptTitle.trim().take(120),
                    "dialogueText" to dialogueText.trim().take(1500),
                    "videoLabel" to videoLabel.trim().take(160),
                    "privateLink" to privateLink.trim().take(300),
                    "description" to description.trim().take(500),
                    "feedback" to "",
                    "status" to "SUBMITTED",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ─── Talent Feed ───
    fun observeTalentPosts(uid: String): Flow<List<TalentPost>> = flow {
        val path = "talentPosts"
        emitAll(
            db.collection(path)
                .whereGreaterThanOrEqualTo("likeCount", 0L)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TalentPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun publishTalentPost(
        authorName: String,
        authorCategory: String,
        postType: String,
        title: String,
        caption: String,
        mediaLabel: String,
    ): Result<Unit> {
        var path = "talentPosts"
        return try {
            val uid = requireUserId()
            require(title.trim().length >= 2) { "Post title must be at least 2 characters." }
            val docRef = db.collection("talentPosts").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to authorName.trim().take(100).ifBlank { "Castivo Artist" },
                    "authorCategory" to authorCategory.trim().take(60),
                    "postType" to if (postType in listOf("REEL", "MONOLOGUE", "PHOTOSHOOT", "DANCE", "BTS")) postType else "REEL",
                    "title" to title.trim().take(120),
                    "caption" to caption.trim().take(600),
                    "mediaLabel" to mediaLabel.trim().take(160),
                    "likeCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun likeTalentPost(postId: String): Result<Unit> {
        var path = "talentPosts/$postId"
        return try {
            requireUserId()
            val docRef = db.collection("talentPosts").document(postId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "likeCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ─── Conversations & Messages ───
    fun observeMyConversations(uid: String): Flow<List<ConversationThread>> = flow {
        val path = "conversations"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantIds", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ConversationThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .logStreamErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeMessages(uid: String, conversationId: String): Flow<List<ChatMessage>> = flow {
        val path = "conversations/$conversationId/messages"
        emitAll(
            db.collection("conversations").document(conversationId)
                .collection("messages")
                .whereArrayContains("participantIds", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun startOrSendMessage(
        peerId: String,
        peerTitle: String,
        senderName: String,
        text: String,
        messageType: String = "TEXT",
    ): Result<String> {
        var path = "conversations"
        return try {
            val uid = requireUserId()
            require(text.trim().isNotEmpty()) { "Message cannot be empty." }
            val ids = listOf(uid, peerId).sorted()
            val convoId = "${ids[0]}_${ids[1]}".take(120)
            val convoRef = db.collection("conversations").document(convoId)
            path = convoRef.path
            val existing = convoRef.get().await()
            if (!existing.exists()) {
                convoRef.set(
                    mapOf(
                        "participantIds" to ids,
                        "title" to peerTitle.trim().take(120).ifBlank { "Castivo Chat" },
                        "lastMessage" to text.trim().take(500),
                        "lastSenderId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                convoRef.update(
                    mapOf(
                        "lastMessage" to text.trim().take(500),
                        "lastSenderId" to uid,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            val msgRef = convoRef.collection("messages").document()
            path = msgRef.path
            msgRef.set(
                mapOf(
                    "participantIds" to ids,
                    "senderId" to uid,
                    "senderName" to senderName.trim().take(100).ifBlank { "Castivo Member" },
                    "text" to text.trim().take(1000),
                    "messageType" to messageType,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(convoId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // ─── Bookings ───
    fun observeMyBookings(uid: String): Flow<List<BookingRequest>> = flow {
        val path = "bookings"
        emitAll(
            db.collection(path)
                .whereEqualTo("clientId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(BookingRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun createBookingInquiry(
        clientName: String,
        providerName: String,
        serviceCategory: String,
        packageName: String,
        priceInr: Long,
        city: String,
        preferredDate: String,
        notes: String,
    ): Result<Unit> {
        var path = "bookings"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("bookings").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "clientId" to uid,
                    "clientName" to clientName.trim().take(100).ifBlank { "Castivo Member" },
                    "providerName" to providerName.trim().take(120).ifBlank { "Castivo Studio Partner" },
                    "serviceCategory" to serviceCategory.trim().take(80),
                    "packageName" to packageName.trim().take(120),
                    "priceInr" to priceInr.coerceIn(0L, 5000000L),
                    "city" to city.trim().take(80),
                    "preferredDate" to preferredDate.trim().take(60),
                    "notes" to notes.trim().take(500),
                    "status" to "REQUESTED",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ─── Acting Academy Enrollment ───
    fun observeMyEnrollment(uid: String): Flow<AcademyEnrollment?> = flow {
        val path = "enrollments/$uid"
        emitAll(
            db.collection("enrollments").document(uid)
                .snapshots()
                .map { it.toObject(AcademyEnrollment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logStreamErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun requestAcademyEnrollment(orderRef: String): Result<Unit> {
        var path = "enrollments"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("enrollments").document(uid)
            path = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "courseId" to "BEGINNER_ACTING_30D",
                        "courseName" to "Beginner Acting Course (30 Days)",
                        "feeInr" to 50L,
                        "status" to "PENDING_PAYMENT",
                        "paymentOrderRef" to orderRef.trim().take(120),
                        "completedLessons" to emptyList<String>(),
                        "attendanceCount" to 0L,
                        "certificateId" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "paymentOrderRef" to orderRef.trim().take(120),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // ─── Verification & Safety Reports ───
    fun observeMyVerificationRequests(uid: String): Flow<List<VerificationRequest>> = flow {
        val path = "verificationRequests"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(VerificationRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun submitVerificationRequest(
        userName: String,
        requestedType: String,
        organizationName: String,
        documentReference: String,
        notes: String,
    ): Result<Unit> {
        var path = "verificationRequests"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("verificationRequests").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "userName" to userName.trim().take(100).ifBlank { "Castivo Member" },
                    "requestedType" to requestedType,
                    "organizationName" to organizationName.trim().take(120),
                    "documentReference" to documentReference.trim().take(200),
                    "notes" to notes.trim().take(500),
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeMySafetyReports(uid: String): Flow<List<SafetyReport>> = flow {
        val path = "reports"
        emitAll(
            db.collection(path)
                .whereEqualTo("reporterId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(SafetyReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun submitSafetyReport(
        targetType: String,
        targetId: String,
        reason: String,
        details: String,
    ): Result<Unit> {
        var path = "reports"
        return try {
            val uid = requireUserId()
            require(reason.trim().length >= 2) { "Please select or enter a report reason." }
            val docRef = db.collection("reports").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "reporterId" to uid,
                    "targetType" to targetType.trim().take(60),
                    "targetId" to targetId.trim().take(128),
                    "reason" to reason.trim().take(120),
                    "details" to details.trim().take(800),
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ─── Super Admin Queries (only called when authenticated as authorized admin) ───
    fun observeAllUsersForAdmin(uid: String): Flow<List<UserAccount>> = flow {
        val path = "users"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logStreamErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeAllVerificationRequestsForAdmin(uid: String): Flow<List<VerificationRequest>> = flow {
        val path = "verificationRequests"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(VerificationRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logStreamErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeAllReportsForAdmin(uid: String): Flow<List<SafetyReport>> = flow {
        val path = "reports"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(SafetyReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun adminReviewVerification(requestId: String, targetUserId: String, approve: Boolean): Result<Unit> {
        var path = "verificationRequests/$requestId"
        return try {
            requireUserId()
            db.collection("verificationRequests").document(requestId).update(
                mapOf(
                    "status" to if (approve) "APPROVED" else "REJECTED",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            if (approve) {
                val artistDoc = db.collection("artistProfiles").document(targetUserId).get().await()
                if (artistDoc.exists()) {
                    db.collection("artistProfiles").document(targetUserId).update(
                        mapOf("verifiedBadge" to true, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
                val recDoc = db.collection("recruiterProfiles").document(targetUserId).get().await()
                if (recDoc.exists()) {
                    db.collection("recruiterProfiles").document(targetUserId).update(
                        mapOf("verifiedBadge" to true, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminResolveReport(reportId: String, newStatus: String): Result<Unit> {
        var path = "reports/$reportId"
        return try {
            requireUserId()
            db.collection("reports").document(reportId).update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
