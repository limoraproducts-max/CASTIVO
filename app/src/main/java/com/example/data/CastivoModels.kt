package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val SUPER_ADMIN_EMAIL = "ankitamandal2225@gmail.com"

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val castivoId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "TALENT",
    val preferredLanguage: String = "EN",
    val state: String = "",
    val district: String = "",
    val city: String = "",
    val onboardingComplete: Boolean = false,
    val termsAccepted: Boolean = false,
    val minorAccount: Boolean = false,
    val guardianConsent: Boolean = false,
    val membershipTier: String = "FREE",
    val accountStatus: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ArtistProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val castivoId: String = "",
    val displayName: String = "",
    val headline: String = "",
    val category: String = "Actor",
    val ageRange: String = "",
    val heightCm: Long = 0L,
    val gender: String = "",
    val city: String = "",
    val state: String = "",
    val languages: List<String> = emptyList(),
    val experienceYears: Long = 0L,
    val skills: List<String> = emptyList(),
    val specialTalents: String = "",
    val availability: String = "Available",
    val preferredLocations: String = "",
    val previousProjects: String = "",
    val education: String = "",
    val bio: String = "",
    val introVideoLink: String = "",
    val publicProfile: Boolean = true,
    val hideSensitiveInfo: Boolean = true,
    val verifiedBadge: Boolean = false,
    val minorAccount: Boolean = false,
    val profileCompleteness: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RecruiterProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val companyName: String = "",
    val category: String = "Casting Director",
    val city: String = "",
    val state: String = "",
    val website: String = "",
    val about: String = "",
    val verifiedBadge: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CastingCall(
    @DocumentId val id: String = "",
    val recruiterId: String = "",
    val projectName: String = "",
    val productionCompany: String = "",
    val roleName: String = "",
    val roleDescription: String = "",
    val category: String = "Film Casting",
    val requiredSkills: List<String> = emptyList(),
    val ageRange: String = "",
    val genderRequirement: String = "Any",
    val languages: List<String> = emptyList(),
    val locationCity: String = "",
    val locationState: String = "",
    val compensationText: String = "",
    val paidType: String = "PAID",
    val experienceLevel: String = "Fresher Friendly",
    val auditionType: String = "SELF_TAPE",
    val deadlineText: String = "",
    val shootingSchedule: String = "",
    val contactInstructions: String = "",
    val scriptSnippet: String = "",
    val fresherFriendly: Boolean = true,
    val recruiterVerified: Boolean = false,
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CastingApplication(
    @DocumentId val id: String = "",
    val castingCallId: String = "",
    val projectName: String = "",
    val roleName: String = "",
    val applicantId: String = "",
    val applicantName: String = "",
    val applicantCastivoId: String = "",
    val recruiterId: String = "",
    val auditionNote: String = "",
    val auditionLink: String = "",
    val status: String = "SUBMITTED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AuditionRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val castingCallId: String = "",
    val title: String = "",
    val scriptTitle: String = "",
    val dialogueText: String = "",
    val videoLabel: String = "",
    val privateLink: String = "",
    val description: String = "",
    val feedback: String = "",
    val status: String = "SUBMITTED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TalentPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorCategory: String = "",
    val postType: String = "REEL",
    val title: String = "",
    val caption: String = "",
    val mediaLabel: String = "",
    val likeCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ConversationThread(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val title: String = "",
    val lastMessage: String = "",
    val lastSenderId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val messageType: String = "TEXT",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BookingRequest(
    @DocumentId val id: String = "",
    val clientId: String = "",
    val clientName: String = "",
    val providerName: String = "",
    val serviceCategory: String = "",
    val packageName: String = "",
    val priceInr: Long = 0L,
    val city: String = "",
    val preferredDate: String = "",
    val notes: String = "",
    val status: String = "REQUESTED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AcademyEnrollment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: String = "BEGINNER_ACTING_30D",
    val courseName: String = "Beginner Acting Course (30 Days)",
    val feeInr: Long = 50L,
    val status: String = "PENDING_PAYMENT",
    val paymentOrderRef: String = "",
    val completedLessons: List<String> = emptyList(),
    val attendanceCount: Long = 0L,
    val certificateId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VerificationRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val requestedType: String = "ARTIST",
    val organizationName: String = "",
    val documentReference: String = "",
    val notes: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SafetyReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetType: String = "Casting Call",
    val targetId: String = "",
    val reason: String = "",
    val details: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BookmarkItem(
    @DocumentId val id: String = "",
    val castingCallId: String = "",
    val projectName: String = "",
    val roleName: String = "",
    val locationCity: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

data class AcademyWeek(
    val weekNumber: Int,
    val title: String,
    val topics: List<String>,
    val liveClasses: List<String>,
    val assignment: String,
)

data class StudioPackage(
    val title: String,
    val category: String,
    val deliverables: String,
    val priceRangeInr: String,
    val estimatedPriceInr: Long,
)

object CastivoCatalog {
    val talentCategories = listOf(
        "Actor", "Actress", "Model", "Fashion Model", "Commercial Model",
        "Photographer", "Dancer", "Influencer", "Voice Artist", "Makeup Artist",
        "Hairstylist", "Supporting Artist", "Background Artist", "Content Creator"
    )

    val recruiterCategories = listOf(
        "Casting Director", "Film Producer", "Director", "Production House",
        "Advertising Agency", "Photographer", "Fashion Brand", "Talent Agency", "Event Organizer"
    )

    val castingCategories = listOf(
        "Film Casting", "TV Serial Casting", "Web Series Casting", "Short Film Casting",
        "Advertisement Casting", "Music Video Casting", "Fashion Photoshoot", "Product Photoshoot",
        "Background Artist Jobs", "Theatre Opportunities", "Brand Promotion", "Voice Acting Jobs"
    )

    val indianStates = listOf(
        "West Bengal", "Maharashtra", "Delhi NCR", "Karnataka", "Tamil Nadu",
        "Telangana", "Kerala", "Gujarat", "Rajasthan", "Uttar Pradesh",
        "Punjab", "Madhya Pradesh", "Bihar", "Odisha", "Assam", "Goa"
    )

    val spokenLanguages = listOf(
        "English", "Hindi", "Bengali", "Marathi", "Tamil", "Telugu",
        "Kannada", "Malayalam", "Gujarati", "Punjabi", "Odia", "Assamese"
    )

    val academySyllabus = listOf(
        AcademyWeek(
            weekNumber = 1,
            title = "Acting Fundamentals",
            topics = listOf(
                "Introduction to Acting",
                "Understanding Emotions",
                "Facial Expressions",
                "Basic Character Development"
            ),
            liveClasses = listOf(
                "Mon 7:00 PM IST • Breaking Stage Fear & Grounding",
                "Wed 7:00 PM IST • Nine Rasas & Emotional Truth",
                "Fri 7:00 PM IST • Building Character Backstory"
            ),
            assignment = "Record a 60-second silent emotion transition video (joy to quiet grief)."
        ),
        AcademyWeek(
            weekNumber = 2,
            title = "Camera & Body Language",
            topics = listOf(
                "Camera Facing",
                "Body Language",
                "Natural Acting",
                "Eye Contact",
                "Scene Performance"
            ),
            liveClasses = listOf(
                "Mon 7:00 PM IST • Framing, Marks & Close-Up Acting",
                "Wed 7:00 PM IST • Subtext & Stillness on Camera",
                "Fri 7:00 PM IST • Live Scene Blocking Practice"
            ),
            assignment = "Record a natural eye-line scene using two different focal distances."
        ),
        AcademyWeek(
            weekNumber = 3,
            title = "Voice & Dialogue",
            topics = listOf(
                "Dialogue Delivery",
                "Voice Modulation",
                "Pronunciation",
                "Hindi & Regional Dialogue Practice",
                "Emotional Dialogue Performance"
            ),
            liveClasses = listOf(
                "Mon 7:00 PM IST • Breath Control & Vocal Resonance",
                "Wed 7:00 PM IST • Diction in Hindi, Bengali & English",
                "Fri 7:00 PM IST • Emotional Dialogue Breakdown"
            ),
            assignment = "Perform a 90-second monologue in your primary language with clear pauses."
        ),
        AcademyWeek(
            weekNumber = 4,
            title = "Audition & Performance",
            topics = listOf(
                "Self-Tape Audition",
                "Audition Preparation",
                "Script Reading",
                "Character Preparation",
                "Final Performance Assessment"
            ),
            liveClasses = listOf(
                "Mon 7:00 PM IST • Self-Tape Lighting, Audio & Framing",
                "Wed 7:00 PM IST • Cold Reading & Direction Adjustments",
                "Fri 7:00 PM IST • Final Assessment & Feedback Panel"
            ),
            assignment = "Submit a complete self-tape slate + scene audition for trainer evaluation."
        )
    )

    val auditionPracticeScripts = listOf(
        Pair(
            "Kolkata Rain — Dramatic Monologue (English / Bengali tone)",
            "I kept the envelope on the table all evening. You promised me you'd tell the truth before the train left Howrah... yet here we are, listening to the rain do all the talking."
        ),
        Pair(
            "The Audition Callback — Contemporary (Hindi)",
            "सर, मुझे पता है मेरे पास बड़े बैनर का नाम नहीं है। पर इस सीन में जो खामोशी है — उसे मैंने जिया है। एक बार कैमरा ऑन कीजिए।"
        ),
        Pair(
            "Brand Commercial — Warm Lifestyle Read",
            "Every morning begins before the city wakes. One quiet moment, one honest ritual — and suddenly the spotlight feels like home."
        ),
    )

    val photoshootPackages = listOf(
        StudioPackage(
            title = "Debut Actor Portfolio",
            category = "Model Portfolio Photography",
            deliverables = "3 Wardrobe Looks • 15 Retouched Headshots • Clean Backdrop",
            priceRangeInr = "₹4,500 – ₹7,500",
            estimatedPriceInr = 5500L
        ),
        StudioPackage(
            title = "Editorial Fashion Lookbook",
            category = "Fashion Photography",
            deliverables = "5 Looks • Hair & Makeup Styling • High-Res Magazine Edits",
            priceRangeInr = "₹12,000 – ₹18,000",
            estimatedPriceInr = 14000L
        ),
        StudioPackage(
            title = "Commercial Brand Shoot",
            category = "Commercial Photography",
            deliverables = "Studio Rental • Lighting Director • 20 Product/Portrait Finals",
            priceRangeInr = "₹15,000 – ₹25,000",
            estimatedPriceInr = 18000L
        ),
        StudioPackage(
            title = "Hair, Makeup & Vanity Prep",
            category = "Makeup Artists & Hairstylists",
            deliverables = "HD Camera-Ready MUA • 2 Hair Changes • On-Set Touch-ups",
            priceRangeInr = "₹3,500 – ₹6,000",
            estimatedPriceInr = 4500L
        ),
    )
}
