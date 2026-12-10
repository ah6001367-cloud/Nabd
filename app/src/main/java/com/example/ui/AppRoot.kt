package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.CarePulseRepository
import com.example.data.ClinicalAiService
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.auth.signOutUser
import com.example.ui.screens.ChronicCareScreen
import com.example.ui.screens.CounselingScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.PresentationDeckScreen
import com.example.ui.screens.SafetyCheckScreen
import com.example.ui.screens.TeamHuddleScreen
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldSoftBg
import com.example.viewmodel.CarePulseViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class CarePulseTab(
    val labelRes: Int,
    val icon: ImageVector,
    val testTag: String
) {
    OVERVIEW(R.string.nav_overview, Icons.Rounded.Dashboard, "nav_overview"),
    COUNSELING(R.string.nav_counseling, Icons.AutoMirrored.Rounded.Assignment, "nav_counseling"),
    SAFETY(R.string.nav_safety, Icons.Rounded.HealthAndSafety, "nav_safety"),
    CHRONIC(R.string.nav_chronic, Icons.Rounded.Favorite, "nav_chronic"),
    HUDDLE(R.string.nav_huddle, Icons.Rounded.Groups, "nav_huddle")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarePulseApp() {
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val aiService = remember { ClinicalAiService() }
    val coroutineScope = rememberCoroutineScope()

    var currentUid by remember { mutableStateOf(Firebase.auth.currentUser?.uid) }
    var currentDisplayName by remember { mutableStateOf(Firebase.auth.currentUser?.displayName) }
    var isAuthBusy by remember { mutableStateOf(false) }
    var authErrorMessage by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUid = auth.currentUser?.uid
            currentDisplayName = auth.currentUser?.displayName
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                currentUid = Firebase.auth.currentUser?.uid
                currentDisplayName = Firebase.auth.currentUser?.displayName
            },
            onUnauthenticated = { /* Stay in immediate guest preview mode */ },
            scope = coroutineScope
        )
    }

    val sessionKey = currentUid ?: "guest_preview"
    var activeTab by rememberSaveable { mutableStateOf(CarePulseTab.OVERVIEW) }
    var showPresentationDeck by rememberSaveable { mutableStateOf(false) }

    if (showPresentationDeck) {
        PresentationDeckScreen(
            onClose = { showPresentationDeck = false },
            onJumpToCounseling = {
                showPresentationDeck = false
                activeTab = CarePulseTab.COUNSELING
            },
            onJumpToSafety = {
                showPresentationDeck = false
                activeTab = CarePulseTab.SAFETY
            },
            onJumpToUhi = {
                showPresentationDeck = false
                activeTab = CarePulseTab.HUDDLE
            }
        )
        return
    }

    key(sessionKey) {
        val repository = remember(currentUid) {
            if (!currentUid.isNullOrBlank()) {
                val dbId = context.getString(R.string.firestore_database_id)
                CarePulseRepository(FirebaseFirestore.getInstance(dbId))
            } else {
                null
            }
        }

        val viewModel: CarePulseViewModel = viewModel(
            key = sessionKey,
            factory = viewModelFactory {
                initializer {
                    CarePulseViewModel(
                        repository = repository,
                        aiService = aiService,
                        currentUserId = currentUid
                    )
                }
            }
        )

        val careCasesState by viewModel.careCasesState.collectAsStateWithLifecycle()
        val savedCardsState by viewModel.savedCardsState.collectAsStateWithLifecycle()
        val counselingState by viewModel.counselingState.collectAsStateWithLifecycle()
        val safetyState by viewModel.safetyState.collectAsStateWithLifecycle()
        val huddleState by viewModel.huddleState.collectAsStateWithLifecycle()
        val actionBanner by viewModel.actionBanner.collectAsStateWithLifecycle()

        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(actionBanner) {
            val msg = actionBanner
            if (!msg.isNullOrBlank()) {
                snackbarHostState.showSnackbar(msg)
                viewModel.clearActionBanner()
            }
        }

        if (activeTab != CarePulseTab.OVERVIEW) {
            BackHandler {
                activeTab = CarePulseTab.OVERVIEW
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.onBackground
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalPharmacy,
                                    contentDescription = null,
                                    tint = DeepEmerald,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = stringResource(id = R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { showPresentationDeck = true },
                                modifier = Modifier.testTag("topbar_presentation_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Slideshow,
                                    contentDescription = "العرض التقديمي للإدارة",
                                    tint = DeepEmerald
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (viewModel.isAuthenticated) EmeraldSoftBg else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.padding(end = 12.dp)
                            ) {
                                Text(
                                    text = if (viewModel.isAuthenticated) "متصل سحابياً" else "وضع الفرع المباشر",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepEmerald,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = NavigationBarDefaults.windowInsets
                        ) {
                            CarePulseTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    modifier = Modifier.testTag(tab.testTag),
                                    icon = {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = stringResource(id = tab.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(id = tab.labelRes),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = DeepEmerald,
                                        selectedTextColor = DeepEmerald,
                                        indicatorColor = EmeraldSoftBg
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            CarePulseTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    modifier = Modifier.testTag(tab.testTag),
                                    icon = {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = stringResource(id = tab.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(id = tab.labelRes),
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = DeepEmerald,
                                        selectedTextColor = DeepEmerald,
                                        indicatorColor = EmeraldSoftBg
                                    )
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (activeTab) {
                            CarePulseTab.OVERVIEW -> {
                                OverviewScreen(
                                    careCasesState = careCasesState,
                                    savedCardsState = savedCardsState,
                                    isAuthenticated = viewModel.isAuthenticated,
                                    userDisplayName = currentDisplayName,
                                    isAuthBusy = isAuthBusy,
                                    authErrorMessage = authErrorMessage,
                                    onNavigateToCounseling = { activeTab = CarePulseTab.COUNSELING },
                                    onNavigateToSafety = { activeTab = CarePulseTab.SAFETY },
                                    onNavigateToChronic = { activeTab = CarePulseTab.CHRONIC },
                                    onNavigateToHuddle = { activeTab = CarePulseTab.HUDDLE },
                                    onOpenPresentation = { showPresentationDeck = true },
                                    onGoogleSignIn = {
                                        if (!isAuthBusy) {
                                            isAuthBusy = true
                                            authErrorMessage = null
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = {
                                                    isAuthBusy = false
                                                    authErrorMessage = null
                                                    currentUid = Firebase.auth.currentUser?.uid
                                                    currentDisplayName = Firebase.auth.currentUser?.displayName
                                                },
                                                onAuthError = { err ->
                                                    isAuthBusy = false
                                                    authErrorMessage = err
                                                },
                                                onAuthCancelled = {
                                                    isAuthBusy = false
                                                },
                                                scope = coroutineScope
                                            )
                                        }
                                    },
                                    onSignOut = {
                                        if (!isAuthBusy) {
                                            isAuthBusy = true
                                            authErrorMessage = null
                                            signOutUser(
                                                credentialManager = credentialManager,
                                                scope = coroutineScope,
                                                onSignOutComplete = {
                                                    isAuthBusy = false
                                                    currentUid = null
                                                    currentDisplayName = null
                                                }
                                            )
                                        }
                                    }
                                )
                            }

                            CarePulseTab.COUNSELING -> {
                                CounselingScreen(
                                    uiState = counselingState,
                                    savedCardsState = savedCardsState,
                                    onMedsChanged = viewModel::updateCounselingMeds,
                                    onContextChanged = viewModel::updateCounselingContext,
                                    onPhoneChanged = viewModel::updateCounselingPhone,
                                    onApplyTemplate = viewModel::applyCounselingTemplate,
                                    onGenerateClick = viewModel::generateCounselingPlan,
                                    onOpenSavedCard = viewModel::openSavedCounselingCard,
                                    onDeleteSavedCard = viewModel::deleteSavedCard
                                )
                            }

                            CarePulseTab.SAFETY -> {
                                SafetyCheckScreen(
                                    uiState = safetyState,
                                    onQueryChanged = viewModel::updateSafetyQuery,
                                    onCheckClick = viewModel::runSafetyCheck,
                                    onOpenCounselingWithDrug = { drugText ->
                                        viewModel.updateCounselingMeds(drugText)
                                        activeTab = CarePulseTab.COUNSELING
                                    }
                                )
                            }

                            CarePulseTab.CHRONIC -> {
                                ChronicCareScreen(
                                    careCasesState = careCasesState,
                                    isAuthenticated = viewModel.isAuthenticated,
                                    onAddCase = viewModel::addChronicCase,
                                    onLogFollowUp = viewModel::logFollowUpTouch,
                                    onDeleteCase = viewModel::deleteCareCase
                                )
                            }

                            CarePulseTab.HUDDLE -> {
                                TeamHuddleScreen(
                                    uiState = huddleState,
                                    onTopicChanged = viewModel::updateHuddleTopic,
                                    onGenerateClick = viewModel::generateAiHuddle
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
