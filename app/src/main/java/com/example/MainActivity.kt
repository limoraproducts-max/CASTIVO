package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.AppLanguage
import com.example.core.UiState
import com.example.core.configureAppCheck
import com.example.core.signOutFromCastivo
import com.example.core.stringsFor
import com.example.data.CastivoRepository
import com.example.data.PreferencesRepository
import com.example.ui.screens.AcademyScreen
import com.example.ui.screens.AiMatchingScreen
import com.example.ui.screens.AuditionRoomScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PhotoshootMarketplaceScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SafetyCenterScreen
import com.example.ui.screens.SuperAdminScreen
import com.example.ui.theme.CastivoTheme
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianSurface
import com.example.viewmodel.CastivoViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private object CastivoRoutes {
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val CREATE = "create"
    const val MESSAGES = "messages"
    const val PROFILE = "profile"
    const val ACADEMY = "academy"
    const val AUDITION = "audition"
    const val AI_MATCH = "ai_match"
    const val PHOTOSHOOT = "photoshoot"
    const val SAFETY = "safety"
    const val ADMIN = "admin"
}

private data class NavTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent BEFORE setContent, ViewModels, or Firebase ops.
        configureAppCheck(this, intent)

        // STEP 2: Enable edge-to-edge luxury display.
        enableEdgeToEdge()

        setContent {
            CastivoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DeepBlack,
                ) {
                    CastivoRootApp()
                }
            }
        }
    }
}

@Composable
private fun CastivoRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsRepo = remember(context) { PreferencesRepository(context.applicationContext) }
    val selectedLanguage by prefsRepo.selectedLanguage.collectAsStateWithLifecycle(initialValue = AppLanguage.EN)

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            selectedLanguage = selectedLanguage,
            onLanguageSelected = { lang ->
                scope.launch { prefsRepo.setLanguage(lang) }
            },
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            },
        )
    } else {
        key(user.uid) {
            CastivoAuthenticatedApp(
                currentUserId = user.uid,
                prefsRepo = prefsRepo,
            )
        }
    }
}

@Composable
private fun CastivoAuthenticatedApp(
    currentUserId: String,
    prefsRepo: PreferencesRepository,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: CastivoViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                CastivoViewModel(
                    repository = CastivoRepository(db),
                    prefs = prefsRepo,
                    currentUserId = currentUserId,
                )
            }
        }
    )

    val language by viewModel.language.collectAsStateWithLifecycle()
    val accountState by viewModel.userAccount.collectAsStateWithLifecycle()
    val artistState by viewModel.myArtistProfile.collectAsStateWithLifecycle()
    val recruiterState by viewModel.myRecruiterProfile.collectAsStateWithLifecycle()
    val publicArtistsState by viewModel.publicArtists.collectAsStateWithLifecycle()
    val castingCallsState by viewModel.openCastingCalls.collectAsStateWithLifecycle()
    val myAppsState by viewModel.myApplications.collectAsStateWithLifecycle()
    val recruiterAppsState by viewModel.recruiterApplications.collectAsStateWithLifecycle()
    val bookmarksState by viewModel.myBookmarks.collectAsStateWithLifecycle()
    val auditionsState by viewModel.myAuditions.collectAsStateWithLifecycle()
    val postsState by viewModel.talentPosts.collectAsStateWithLifecycle()
    val conversationsState by viewModel.conversations.collectAsStateWithLifecycle()
    val activeConvoId by viewModel.activeConversationId.collectAsStateWithLifecycle()
    val activeMessagesState by viewModel.activeMessages.collectAsStateWithLifecycle()
    val bookingsState by viewModel.myBookings.collectAsStateWithLifecycle()
    val enrollmentState by viewModel.myEnrollment.collectAsStateWithLifecycle()
    val verificationsState by viewModel.myVerificationRequests.collectAsStateWithLifecycle()
    val reportsState by viewModel.mySafetyReports.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminUsers.collectAsStateWithLifecycle()
    val adminVerifsState by viewModel.adminVerifications.collectAsStateWithLifecycle()
    val adminReportsState by viewModel.adminReports.collectAsStateWithLifecycle()
    val aiState by viewModel.aiMatchState.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val account = (accountState as? UiState.Success)?.data
    val needsOnboarding = accountState is UiState.Success && (account == null || !account.onboardingComplete)

    if (needsOnboarding) {
        OnboardingScreen(
            initialName = viewModel.currentDisplayName,
            selectedLanguage = language,
            onLanguageChange = viewModel::setLanguage,
            onSubmit = { fullName, phone, role, lang, state, district, city, minor, consent, terms ->
                viewModel.completeOnboarding(
                    fullName, phone, role, lang, state, district, city, minor, consent, terms,
                    onDone = {}
                )
            },
        )
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: CastivoRoutes.HOME
    val strings = stringsFor(language)
    val snackbarHostState = remember { SnackbarHostState() }
    var discoverInitialTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(snackbarMsg) {
        val m = snackbarMsg
        if (m != null) {
            snackbarHostState.showSnackbar(m)
            viewModel.clearSnackbar()
        }
    }

    val tabs = listOf(
        NavTab(CastivoRoutes.HOME, strings.navHome, Icons.Rounded.Home),
        NavTab(CastivoRoutes.DISCOVER, strings.navDiscover, Icons.Rounded.Explore),
        NavTab(CastivoRoutes.CREATE, strings.navCreate, Icons.Rounded.AddCircle),
        NavTab(CastivoRoutes.MESSAGES, strings.navMessages, Icons.Rounded.ChatBubble),
        NavTab(CastivoRoutes.PROFILE, strings.navProfile, Icons.Rounded.Person),
    )

    val topLevelRoutes = tabs.map { it.route }.toSet()
    val showBottomBar = currentRoute in topLevelRoutes

    val userName = account?.fullName?.ifBlank { null }
        ?: viewModel.currentDisplayName.ifBlank { "Castivo Member" }

    Scaffold(
        containerColor = DeepBlack,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = ObsidianSurface) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (tab.route == CastivoRoutes.DISCOVER) discoverInitialTab = 0
                                navController.navigate(tab.route) {
                                    popUpTo(CastivoRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = LuxuryGold,
                                selectedTextColor = ChampagneGold,
                                unselectedIconColor = MutedSilver,
                                unselectedTextColor = MutedSilver,
                                indicatorColor = LuxuryGold.copy(alpha = 0.16f),
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepBlack)
                .padding(innerPadding),
        ) {
            NavHost(
                navController = navController,
                startDestination = CastivoRoutes.HOME,
            ) {
                composable(CastivoRoutes.HOME) {
                    HomeScreen(
                        language = language,
                        userName = userName,
                        castingCallsState = castingCallsState,
                        artistsState = publicArtistsState,
                        onOpenDiscoverCastings = {
                            discoverInitialTab = 0
                            navController.navigate(CastivoRoutes.DISCOVER) {
                                launchSingleTop = true
                            }
                        },
                        onOpenDiscoverTalent = {
                            discoverInitialTab = 1
                            navController.navigate(CastivoRoutes.DISCOVER) {
                                launchSingleTop = true
                            }
                        },
                        onOpenAcademy = { navController.navigate(CastivoRoutes.ACADEMY) },
                        onOpenAuditionRoom = { navController.navigate(CastivoRoutes.AUDITION) },
                        onOpenAiMatcher = { navController.navigate(CastivoRoutes.AI_MATCH) },
                        onOpenPhotoshootMarket = { navController.navigate(CastivoRoutes.PHOTOSHOOT) },
                        onOpenTalentFeed = {
                            discoverInitialTab = 2
                            navController.navigate(CastivoRoutes.DISCOVER) {
                                launchSingleTop = true
                            }
                        },
                        onOpenSafetyCenter = { navController.navigate(CastivoRoutes.SAFETY) },
                        onOpenProfile = {
                            navController.navigate(CastivoRoutes.PROFILE) {
                                launchSingleTop = true
                            }
                        },
                        onOpenCreate = {
                            navController.navigate(CastivoRoutes.CREATE) {
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(CastivoRoutes.DISCOVER) {
                    DiscoverScreen(
                        language = language,
                        initialTab = discoverInitialTab,
                        currentUserId = currentUserId,
                        castingCallsState = castingCallsState,
                        artistsState = publicArtistsState,
                        talentPostsState = postsState,
                        bookmarksState = bookmarksState,
                        onApply = { call, note, link -> viewModel.applyToCasting(call, note, link) },
                        onToggleBookmark = { call, isSaved -> viewModel.toggleBookmark(call, isSaved) },
                        onLikePost = { postId -> viewModel.likePost(postId) },
                        onReport = { type, id, reason -> viewModel.submitSafetyReport(type, id, reason, "Submitted from Discover") },
                        onMessagePeer = { peerId, peerTitle ->
                            viewModel.sendDirectMessage(
                                peerId = peerId,
                                peerTitle = peerTitle,
                                text = "Hello! Connecting via Castivo.",
                                onSent = { cid ->
                                    viewModel.openConversation(cid)
                                    navController.navigate(CastivoRoutes.MESSAGES) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        },
                        onOpenCreate = { navController.navigate(CastivoRoutes.CREATE) },
                    )
                }

                composable(CastivoRoutes.CREATE) {
                    val rec = (recruiterState as? UiState.Success)?.data
                    CreateScreen(
                        defaultRole = account?.role ?: "TALENT",
                        defaultCompany = rec?.companyName.orEmpty(),
                        onPublishCasting = { call ->
                            viewModel.publishCastingCall(call) {
                                discoverInitialTab = 0
                                navController.navigate(CastivoRoutes.DISCOVER) { launchSingleTop = true }
                            }
                        },
                        onPublishPost = { postType, title, caption, mediaLabel ->
                            viewModel.publishTalentPost(postType, title, caption, mediaLabel) {
                                discoverInitialTab = 2
                                navController.navigate(CastivoRoutes.DISCOVER) { launchSingleTop = true }
                            }
                        },
                    )
                }

                composable(CastivoRoutes.MESSAGES) {
                    MessagesScreen(
                        currentUserId = currentUserId,
                        conversationsState = conversationsState,
                        activeConversationId = activeConvoId,
                        activeMessagesState = activeMessagesState,
                        onOpenConversation = { thread -> viewModel.openConversation(thread.id) },
                        onCloseConversation = { viewModel.clearActiveConversation() },
                        onSendMessage = { peerId, peerTitle, text ->
                            viewModel.sendDirectMessage(peerId, peerTitle, text)
                        },
                        onOpenDiscover = { navController.navigate(CastivoRoutes.DISCOVER) },
                    )
                }

                composable(CastivoRoutes.PROFILE) {
                    ProfileScreen(
                        language = language,
                        isSuperAdmin = viewModel.isSuperAdmin,
                        accountState = accountState,
                        artistProfileState = artistState,
                        recruiterProfileState = recruiterState,
                        myApplicationsState = myAppsState,
                        recruiterApplicationsState = recruiterAppsState,
                        myVerificationsState = verificationsState,
                        onSaveArtistProfile = { viewModel.saveArtistProfile(it) },
                        onSaveRecruiterProfile = { viewModel.saveRecruiterProfile(it) },
                        onUpdateApplicationStatus = { appId, status -> viewModel.updateApplicationStatus(appId, status) },
                        onSubmitVerification = { t, org, ref, notes -> viewModel.submitVerification(t, org, ref, notes) },
                        onLanguageChange = viewModel::setLanguage,
                        onOpenSafetyCenter = { navController.navigate(CastivoRoutes.SAFETY) },
                        onOpenAdminConsole = { navController.navigate(CastivoRoutes.ADMIN) },
                        onRequestDeletion = viewModel::requestAccountDeletion,
                        onSignOut = {
                            signOutFromCastivo(credentialManager, scope)
                        },
                    )
                }

                composable(CastivoRoutes.ACADEMY) {
                    AcademyScreen(
                        studentName = userName,
                        enrollmentState = enrollmentState,
                        onRequestEnrollment = { orderRef -> viewModel.requestAcademyEnrollment(orderRef) },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(CastivoRoutes.AUDITION) {
                    AuditionRoomScreen(
                        auditionsState = auditionsState,
                        onSaveAudition = { title, scriptTitle, dialogue, videoLabel, link, desc ->
                            viewModel.saveAudition(title, scriptTitle, dialogue, videoLabel, link, desc)
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(CastivoRoutes.AI_MATCH) {
                    AiMatchingScreen(
                        aiState = aiState,
                        onRunMatch = { brief, mode -> viewModel.runAiTalentMatch(brief, mode) },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(CastivoRoutes.PHOTOSHOOT) {
                    PhotoshootMarketplaceScreen(
                        bookingsState = bookingsState,
                        onCreateBooking = { provider, cat, pkg, price, city, date, notes ->
                            viewModel.createBooking(provider, cat, pkg, price, city, date, notes)
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(CastivoRoutes.SAFETY) {
                    SafetyCenterScreen(
                        reportsState = reportsState,
                        onSubmitReport = { t, id, reason, details ->
                            viewModel.submitSafetyReport(t, id, reason, details)
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(CastivoRoutes.ADMIN) {
                    SuperAdminScreen(
                        usersState = adminUsersState,
                        verificationsState = adminVerifsState,
                        reportsState = adminReportsState,
                        onReviewVerification = { reqId, uid, approve ->
                            viewModel.adminReviewVerification(reqId, uid, approve)
                        },
                        onResolveReport = { reportId, status ->
                            viewModel.adminResolveReport(reportId, status)
                        },
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
