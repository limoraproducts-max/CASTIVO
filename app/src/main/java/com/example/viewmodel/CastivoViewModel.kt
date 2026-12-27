package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiMatchReport
import com.example.ai.CastivoAiMatcher
import com.example.core.AppLanguage
import com.example.core.UiState
import com.example.data.AcademyEnrollment
import com.example.data.ArtistProfile
import com.example.data.AuditionRecord
import com.example.data.BookingRequest
import com.example.data.BookmarkItem
import com.example.data.CastingApplication
import com.example.data.CastingCall
import com.example.data.CastivoRepository
import com.example.data.ChatMessage
import com.example.data.ConversationThread
import com.example.data.PreferencesRepository
import com.example.data.RecruiterProfile
import com.example.data.SUPER_ADMIN_EMAIL
import com.example.data.SafetyReport
import com.example.data.TalentPost
import com.example.data.UserAccount
import com.example.data.VerificationRequest
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CastivoViewModel(
    private val repository: CastivoRepository,
    private val prefs: PreferencesRepository,
    private val currentUserId: String,
    private val aiMatcher: CastivoAiMatcher = CastivoAiMatcher(),
) : ViewModel() {

    private val currentUser = Firebase.auth.currentUser

    val currentDisplayName: String
        get() = currentUser?.displayName.orEmpty()

    val isSuperAdmin: Boolean
        get() {
            val email = currentUser?.email?.lowercase().orEmpty()
            return currentUser?.isEmailVerified == true && email == SUPER_ADMIN_EMAIL.lowercase()
        }

    val language: StateFlow<AppLanguage> = prefs.selectedLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppLanguage.EN)

    val userAccount: StateFlow<UiState<UserAccount?>> =
        repository.observeUserAccount(currentUserId).asUiState()

    val myArtistProfile: StateFlow<UiState<ArtistProfile?>> =
        repository.observeMyArtistProfile(currentUserId).asUiState()

    val myRecruiterProfile: StateFlow<UiState<RecruiterProfile?>> =
        repository.observeMyRecruiterProfile(currentUserId).asUiState()

    val publicArtists: StateFlow<UiState<List<ArtistProfile>>> =
        repository.observePublicArtistProfiles(currentUserId).asUiState()

    val openCastingCalls: StateFlow<UiState<List<CastingCall>>> =
        repository.observeOpenCastingCalls(currentUserId).asUiState()

    val myApplications: StateFlow<UiState<List<CastingApplication>>> =
        repository.observeMyApplications(currentUserId).asUiState()

    val recruiterApplications: StateFlow<UiState<List<CastingApplication>>> =
        repository.observeRecruiterApplications(currentUserId).asUiState()

    val myBookmarks: StateFlow<UiState<List<BookmarkItem>>> =
        repository.observeBookmarks(currentUserId).asUiState()

    val myAuditions: StateFlow<UiState<List<AuditionRecord>>> =
        repository.observeMyAuditions(currentUserId).asUiState()

    val talentPosts: StateFlow<UiState<List<TalentPost>>> =
        repository.observeTalentPosts(currentUserId).asUiState()

    val conversations: StateFlow<UiState<List<ConversationThread>>> =
        repository.observeMyConversations(currentUserId).asUiState()

    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    val activeMessages: StateFlow<UiState<List<ChatMessage>>> = _activeConversationId
        .flatMapLatest { convoId ->
            if (convoId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeMessages(currentUserId, convoId)
                    .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
                    .catch { err ->
                        if (err is CancellationException) throw err
                        emit(UiState.Error(err.message ?: "Unable to load messages."))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Success(emptyList()))

    val myBookings: StateFlow<UiState<List<BookingRequest>>> =
        repository.observeMyBookings(currentUserId).asUiState()

    val myEnrollment: StateFlow<UiState<AcademyEnrollment?>> =
        repository.observeMyEnrollment(currentUserId).asUiState()

    val myVerificationRequests: StateFlow<UiState<List<VerificationRequest>>> =
        repository.observeMyVerificationRequests(currentUserId).asUiState()

    val mySafetyReports: StateFlow<UiState<List<SafetyReport>>> =
        repository.observeMySafetyReports(currentUserId).asUiState()

    // Admin streams only attach when verified as the Super Admin account
    val adminUsers: StateFlow<UiState<List<UserAccount>>> = if (isSuperAdmin) {
        repository.observeAllUsersForAdmin(currentUserId).asUiState()
    } else {
        MutableStateFlow(UiState.Success(emptyList()))
    }

    val adminVerifications: StateFlow<UiState<List<VerificationRequest>>> = if (isSuperAdmin) {
        repository.observeAllVerificationRequestsForAdmin(currentUserId).asUiState()
    } else {
        MutableStateFlow(UiState.Success(emptyList()))
    }

    val adminReports: StateFlow<UiState<List<SafetyReport>>> = if (isSuperAdmin) {
        repository.observeAllReportsForAdmin(currentUserId).asUiState()
    } else {
        MutableStateFlow(UiState.Success(emptyList()))
    }

    private val _aiMatchState = MutableStateFlow<UiState<AiMatchReport>?>(null)
    val aiMatchState: StateFlow<UiState<AiMatchReport>?> = _aiMatchState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private fun <T> Flow<T>.asUiState(): StateFlow<UiState<T>> = this
        .map<T, UiState<T>> { UiState.Success(it) }
        .catch { err ->
            if (err is CancellationException) throw err
            emit(UiState.Error(err.message ?: "Unable to sync with Castivo."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    private fun currentNameOrFallback(): String {
        val acc = (userAccount.value as? UiState.Success)?.data
        return acc?.fullName?.ifBlank { null }
            ?: currentDisplayName.ifBlank { "Castivo Member" }
    }

    private fun currentCastivoId(): String {
        val acc = (userAccount.value as? UiState.Success)?.data
        return acc?.castivoId?.ifBlank { null } ?: repository.generateCastivoId(currentUserId)
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            prefs.setLanguage(lang)
            repository.updatePreferredLanguage(lang.code)
        }
    }

    fun completeOnboarding(
        fullName: String,
        phone: String,
        role: String,
        lang: AppLanguage,
        state: String,
        district: String,
        city: String,
        minorAccount: Boolean,
        guardianConsent: Boolean,
        termsAccepted: Boolean,
        onDone: () -> Unit,
    ) {
        viewModelScope.launch {
            prefs.setLanguage(lang)
            repository.saveUserAccountOnboarding(
                fullName = fullName,
                phone = phone,
                role = role,
                preferredLanguage = lang.code,
                state = state,
                district = district,
                city = city,
                minorAccount = minorAccount,
                guardianConsent = guardianConsent,
                termsAccepted = termsAccepted,
            ).onSuccess {
                _snackbarMessage.value = "Welcome to Castivo!"
                onDone()
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Could not save onboarding details."
            }
        }
    }

    fun saveArtistProfile(profile: ArtistProfile) {
        viewModelScope.launch {
            repository.saveArtistProfile(profile)
                .onSuccess { _snackbarMessage.value = "Artist portfolio saved." }
                .onFailure { _snackbarMessage.value = it.message ?: "Failed to save artist profile." }
        }
    }

    fun saveRecruiterProfile(profile: RecruiterProfile) {
        viewModelScope.launch {
            repository.saveRecruiterProfile(profile)
                .onSuccess { _snackbarMessage.value = "Recruiter profile saved." }
                .onFailure { _snackbarMessage.value = it.message ?: "Failed to save recruiter profile." }
        }
    }

    fun publishCastingCall(call: CastingCall, onPublished: () -> Unit) {
        viewModelScope.launch {
            repository.publishCastingCall(call)
                .onSuccess {
                    _snackbarMessage.value = "Casting call published."
                    onPublished()
                }
                .onFailure { _snackbarMessage.value = it.message ?: "Could not publish casting call." }
        }
    }

    fun applyToCasting(call: CastingCall, auditionNote: String, auditionLink: String) {
        viewModelScope.launch {
            repository.submitApplication(
                castingCall = call,
                applicantName = currentNameOrFallback(),
                applicantCastivoId = currentCastivoId(),
                auditionNote = auditionNote,
                auditionLink = auditionLink,
            ).onSuccess {
                _snackbarMessage.value = "Application submitted for ${call.roleName}."
            }.onFailure {
                _snackbarMessage.value = it.message ?: "Could not submit application."
            }
        }
    }

    fun updateApplicationStatus(appId: String, newStatus: String) {
        viewModelScope.launch {
            repository.updateApplicationStatus(appId, newStatus)
                .onSuccess { _snackbarMessage.value = "Application updated to $newStatus." }
                .onFailure { _snackbarMessage.value = it.message ?: "Could not update status." }
        }
    }

    fun toggleBookmark(call: CastingCall, isCurrentlySaved: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmark(call, isCurrentlySaved)
                .onSuccess {
                    _snackbarMessage.value = if (isCurrentlySaved) "Removed from saved." else "Casting call saved."
                }
                .onFailure { _snackbarMessage.value = it.message ?: "Bookmark update failed." }
        }
    }

    fun publishTalentPost(
        postType: String,
        title: String,
        caption: String,
        mediaLabel: String,
        onPublished: () -> Unit,
    ) {
        viewModelScope.launch {
            val artist = (myArtistProfile.value as? UiState.Success)?.data
            val category = artist?.category?.ifBlank { null } ?: "Artist"
            repository.publishTalentPost(
                authorName = currentNameOrFallback(),
                authorCategory = category,
                postType = postType,
                title = title,
                caption = caption,
                mediaLabel = mediaLabel,
            ).onSuccess {
                _snackbarMessage.value = "Post shared to Talent Feed."
                onPublished()
            }.onFailure {
                _snackbarMessage.value = it.message ?: "Could not publish post."
            }
        }
    }

    fun likePost(postId: String) {
        viewModelScope.launch {
            repository.likeTalentPost(postId)
                .onFailure { _snackbarMessage.value = it.message ?: "Could not like post." }
        }
    }

    fun openConversation(conversationId: String) {
        _activeConversationId.value = conversationId
    }

    fun clearActiveConversation() {
        _activeConversationId.value = null
    }

    fun sendDirectMessage(
        peerId: String,
        peerTitle: String,
        text: String,
        onSent: (String) -> Unit = {},
    ) {
        viewModelScope.launch {
            repository.startOrSendMessage(
                peerId = peerId,
                peerTitle = peerTitle,
                senderName = currentNameOrFallback(),
                text = text,
            ).onSuccess { convoId ->
                onSent(convoId)
            }.onFailure {
                _snackbarMessage.value = it.message ?: "Could not send message."
            }
        }
    }

    fun saveAudition(
        title: String,
        scriptTitle: String,
        dialogueText: String,
        videoLabel: String,
        privateLink: String,
        description: String,
    ) {
        viewModelScope.launch {
            repository.saveAuditionRecord(
                title = title,
                scriptTitle = scriptTitle,
                dialogueText = dialogueText,
                videoLabel = videoLabel,
                privateLink = privateLink,
                description = description,
            ).onSuccess {
                _snackbarMessage.value = "Audition saved to Audition Room."
            }.onFailure {
                _snackbarMessage.value = it.message ?: "Could not save audition."
            }
        }
    }

    fun createBooking(
        providerName: String,
        serviceCategory: String,
        packageName: String,
        priceInr: Long,
        city: String,
        preferredDate: String,
        notes: String,
    ) {
        viewModelScope.launch {
            repository.createBookingInquiry(
                clientName = currentNameOrFallback(),
                providerName = providerName,
                serviceCategory = serviceCategory,
                packageName = packageName,
                priceInr = priceInr,
                city = city,
                preferredDate = preferredDate,
                notes = notes,
            ).onSuccess {
                _snackbarMessage.value = "Studio booking inquiry sent."
            }.onFailure {
                _snackbarMessage.value = it.message ?: "Could not submit booking."
            }
        }
    }

    fun requestAcademyEnrollment(orderRef: String) {
        viewModelScope.launch {
            repository.requestAcademyEnrollment(orderRef)
                .onSuccess { _snackbarMessage.value = "Enrollment request recorded." }
                .onFailure { _snackbarMessage.value = it.message ?: "Could not request enrollment." }
        }
    }

    fun submitVerification(
        requestedType: String,
        organizationName: String,
        documentReference: String,
        notes: String,
    ) {
        viewModelScope.launch {
            repository.submitVerificationRequest(
                userName = currentNameOrFallback(),
                requestedType = requestedType,
                organizationName = organizationName,
                documentReference = documentReference,
                notes = notes,
            ).onSuccess {
                _snackbarMessage.value = "Verification request submitted for review."
            }.onFailure {
                _snackbarMessage.value = it.message ?: "Could not submit verification."
            }
        }
    }

    fun submitSafetyReport(
        targetType: String,
        targetId: String,
        reason: String,
        details: String,
    ) {
        viewModelScope.launch {
            repository.submitSafetyReport(targetType, targetId, reason, details)
                .onSuccess { _snackbarMessage.value = "Safety report submitted." }
                .onFailure { _snackbarMessage.value = it.message ?: "Could not submit report." }
        }
    }

    fun requestAccountDeletion() {
        viewModelScope.launch {
            repository.requestAccountDeletion()
                .onSuccess { _snackbarMessage.value = "Account deletion request submitted." }
                .onFailure { _snackbarMessage.value = it.message ?: "Could not submit deletion request." }
        }
    }

    fun adminReviewVerification(requestId: String, targetUserId: String, approve: Boolean) {
        if (!isSuperAdmin) return
        viewModelScope.launch {
            repository.adminReviewVerification(requestId, targetUserId, approve)
                .onSuccess {
                    _snackbarMessage.value = if (approve) "Verification approved." else "Verification rejected."
                }
                .onFailure { _snackbarMessage.value = it.message ?: "Review action failed." }
        }
    }

    fun adminResolveReport(reportId: String, newStatus: String) {
        if (!isSuperAdmin) return
        viewModelScope.launch {
            repository.adminResolveReport(reportId, newStatus)
                .onSuccess { _snackbarMessage.value = "Report marked as $newStatus." }
                .onFailure { _snackbarMessage.value = it.message ?: "Could not update report." }
        }
    }

    fun runAiTalentMatch(brief: String, mode: String) {
        val cleaned = brief.trim()
        if (cleaned.length < 5) {
            _snackbarMessage.value = "Please enter at least 5 characters describing your role or goal."
            return
        }
        viewModelScope.launch {
            _aiMatchState.value = UiState.Loading
            try {
                val artists = (publicArtists.value as? UiState.Success)?.data.orEmpty()
                val calls = (openCastingCalls.value as? UiState.Success)?.data.orEmpty()
                val report = aiMatcher.analyzeMatch(
                    queryBrief = cleaned,
                    artistProfiles = artists,
                    castingCalls = calls,
                    mode = mode,
                )
                _aiMatchState.value = UiState.Success(report)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiMatchState.value = UiState.Error(e.message ?: "AI matching failed. Please try again.")
            }
        }
    }
}
