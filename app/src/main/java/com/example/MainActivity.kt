package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.CareDeskRepository
import com.example.data.DoctorContact
import com.example.data.LocalAppStrings
import com.example.data.SupportedLanguages
import com.example.data.Translations
import com.example.data.UiState
import com.example.data.UserPreferences
import com.example.ui.CareDeskViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.findActivity
import com.example.ui.auth.signOutCareDesk
import com.example.ui.components.BookSerialSheet
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.PinLockOverlay
import com.example.ui.components.SupportTicketSheet
import com.example.ui.screens.DoctorsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.HubSection
import com.example.ui.screens.SerialsScreen
import com.example.ui.screens.StoreScreen
import com.example.ui.theme.CareDeskTheme
import com.example.ui.theme.LocalCareDeskExtras
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class MainTab(val icon: ImageVector) {
    HOME(Icons.Rounded.Home),
    DOCTORS(Icons.Rounded.LocalHospital),
    SERIALS(Icons.Rounded.ConfirmationNumber),
    STORE(Icons.Rounded.Medication),
    HUB(Icons.Rounded.Apps)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CareDeskRootApp()
        }
    }
}

@Composable
fun CareDeskRootApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    // Local pre-auth preferences for Dark/White & Language switching on Sign-In screen
    var preAuthDark by rememberSaveable { mutableStateOf(false) }
    var preAuthLang by rememberSaveable { mutableStateOf("en") }
    var showPreAuthLangSheet by remember { mutableStateOf(false) }

    val user = currentUser
    if (user == null) {
        val lang = SupportedLanguages.byCode(preAuthLang)
        val strings = Translations.forCode(preAuthLang)
        CompositionLocalProvider(
            LocalAppStrings provides strings,
            LocalLayoutDirection provides if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            CareDeskTheme(darkTheme = preAuthDark) {
                AuthScreen(
                    darkTheme = preAuthDark,
                    onToggleTheme = { preAuthDark = !preAuthDark },
                    onOpenLanguage = { showPreAuthLangSheet = true },
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser }
                )
                if (showPreAuthLangSheet) {
                    LanguagePickerSheet(
                        currentCode = preAuthLang,
                        onSelect = { code, _ -> preAuthLang = code },
                        onDismiss = { showPreAuthLangSheet = false }
                    )
                }
            }
        }
    } else {
        key(user.uid) {
            val viewModel: CareDeskViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                        CareDeskViewModel(
                            repository = CareDeskRepository(db),
                            currentUserId = user.uid,
                            userDisplayName = user.displayName ?: user.email?.substringBefore("@") ?: "CareDesk Member",
                            userEmail = user.email ?: ""
                        )
                    }
                }
            )
            CareDeskAuthenticatedShell(viewModel = viewModel)
        }
    }
}

private data class TicketSheetRequest(
    val targetType: String,
    val targetName: String,
    val category: String,
    val priority: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CareDeskAuthenticatedShell(viewModel: CareDeskViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val prefsState by viewModel.preferencesState.collectAsStateWithLifecycle()
    val bookingsState by viewModel.bookingsState.collectAsStateWithLifecycle()
    val messagesState by viewModel.doctorMessagesState.collectAsStateWithLifecycle()
    val ticketsState by viewModel.supportTicketsState.collectAsStateWithLifecycle()
    val storeState by viewModel.storeUpdatesState.collectAsStateWithLifecycle()
    val adsState by viewModel.adCampaignsState.collectAsStateWithLifecycle()
    val logsState by viewModel.privacyLogsState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val isAppLocked by viewModel.isAppLocked.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val prefs = (prefsState as? UiState.Success)?.data ?: UserPreferences(userId = viewModel.currentUserId)
    val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val tickets = (ticketsState as? UiState.Success)?.data.orEmpty()
    val storeUpdates = (storeState as? UiState.Success)?.data.orEmpty()
    val campaigns = (adsState as? UiState.Success)?.data.orEmpty()
    val privacyLogs = (logsState as? UiState.Success)?.data.orEmpty()

    val lang = remember(prefs.languageCode) { SupportedLanguages.byCode(prefs.languageCode) }
    val strings = remember(prefs.languageCode) { Translations.forCode(prefs.languageCode) }

    var activeTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var hubSection by rememberSaveable { mutableStateOf(HubSection.ADS) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var showBookSheet by remember { mutableStateOf(false) }
    var preselectedDoctor by remember { mutableStateOf<DoctorContact?>(null) }
    var ticketRequest by remember { mutableStateOf<TicketSheetRequest?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    // Real Android FLAG_SECURE screenshot blocking for Hard Privacy
    DisposableEffect(prefs.secureScreenEnabled) {
        val activity = context.findActivity()
        if (prefs.secureScreenEnabled) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose { }
    }

    // Auto-lock on background when PIN lock & autoLockEnabled are active
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.lockIfPinEnabled()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Return to Home tab on Android Back from secondary tabs
    BackHandler(enabled = activeTab != MainTab.HOME && !isAppLocked) {
        activeTab = MainTab.HOME
    }

    val doSignOut = {
        signOutCareDesk(credentialManager = credentialManager, scope = scope)
    }

    CompositionLocalProvider(
        LocalAppStrings provides strings,
        LocalLayoutDirection provides if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
        CareDeskTheme(darkTheme = prefs.darkTheme) {
            if (isAppLocked) {
                PinLockOverlay(
                    onUnlock = { pin -> viewModel.attemptUnlock(pin) },
                    onForgotSignOut = doSignOut
                )
            } else {
                val extras = LocalCareDeskExtras.current
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    val tabLabel: (MainTab) -> String = { tab ->
                        when (tab) {
                            MainTab.HOME -> strings.navHome
                            MainTab.DOCTORS -> strings.navDoctors
                            MainTab.SERIALS -> strings.navSerials
                            MainTab.STORE -> strings.navStore
                            MainTab.HUB -> strings.navMore
                        }
                    }

                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        containerColor = MaterialTheme.colorScheme.background,
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = when (activeTab) {
                                            MainTab.HOME -> strings.appName
                                            MainTab.DOCTORS -> strings.navDoctors
                                            MainTab.SERIALS -> strings.navSerials
                                            MainTab.STORE -> strings.navStore
                                            MainTab.HUB -> strings.navMore
                                        },
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.background
                                ),
                                actions = {
                                    IconButton(
                                        onClick = {
                                            activeTab = MainTab.HUB
                                            hubSection = HubSection.HELPLINE
                                        },
                                        modifier = Modifier.testTag("topbar_helpline_button")
                                    ) {
                                        Icon(
                                            Icons.Rounded.PhoneInTalk,
                                            contentDescription = "24/7 Helpline",
                                            tint = extras.urgent
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (prefs.pinEnabled) viewModel.lockNow()
                                            else {
                                                activeTab = MainTab.HUB
                                                hubSection = HubSection.PRIVACY
                                            }
                                        },
                                        modifier = Modifier.testTag("topbar_privacy_button")
                                    ) {
                                        Icon(
                                            Icons.Rounded.Lock,
                                            contentDescription = "Hard Privacy Shield",
                                            tint = if (prefs.privacyModeEnabled) extras.success else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { showLanguageSheet = true },
                                        modifier = Modifier.testTag("topbar_language_button")
                                    ) {
                                        Icon(Icons.Rounded.Language, contentDescription = "Change language")
                                    }
                                    IconButton(
                                        onClick = { viewModel.toggleDarkTheme() },
                                        modifier = Modifier.testTag("topbar_theme_button")
                                    ) {
                                        Icon(
                                            imageVector = if (prefs.darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                            contentDescription = "Toggle dark or white theme"
                                        )
                                    }
                                }
                            )
                        },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ) {
                                    MainTab.entries.forEach { tab ->
                                        NavigationBarItem(
                                            selected = activeTab == tab,
                                            onClick = { activeTab = tab },
                                            icon = {
                                                Icon(tab.icon, contentDescription = tabLabel(tab), modifier = Modifier.size(22.dp))
                                            },
                                            label = { Text(tabLabel(tab), maxLines = 1) },
                                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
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
                            if (useRail) {
                                NavigationRail(
                                    modifier = Modifier.fillMaxHeight(),
                                    containerColor = MaterialTheme.colorScheme.surface
                                ) {
                                    MainTab.entries.forEach { tab ->
                                        NavigationRailItem(
                                            selected = activeTab == tab,
                                            onClick = { activeTab = tab },
                                            icon = { Icon(tab.icon, contentDescription = tabLabel(tab)) },
                                            label = { Text(tabLabel(tab), maxLines = 1) }
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Box(modifier = Modifier.fillMaxSize().widthIn(max = 840.dp)) {
                                    when (activeTab) {
                                        MainTab.HOME -> HomeScreen(
                                            userDisplayName = viewModel.userDisplayName,
                                            bookings = bookings,
                                            doctorMessages = messages,
                                            tickets = tickets,
                                            storeUpdates = storeUpdates,
                                            campaigns = campaigns,
                                            privacyModeEnabled = prefs.privacyModeEnabled,
                                            maskPatientData = prefs.maskPatientData,
                                            onBookSerial = {
                                                preselectedDoctor = null
                                                showBookSheet = true
                                            },
                                            onOpenDoctors = { activeTab = MainTab.DOCTORS },
                                            onOpenSerials = { activeTab = MainTab.SERIALS },
                                            onOpenStore = { activeTab = MainTab.STORE },
                                            onOpenItDesk = { activeTab = MainTab.HUB; hubSection = HubSection.IT_DESK },
                                            onOpenHelpline = { activeTab = MainTab.HUB; hubSection = HubSection.HELPLINE },
                                            onOpenPrivacy = { activeTab = MainTab.HUB; hubSection = HubSection.PRIVACY },
                                            onOpenAds = { activeTab = MainTab.HUB; hubSection = HubSection.ADS },
                                            onCampaignClick = { viewModel.recordCampaignClick(it) }
                                        )

                                        MainTab.DOCTORS -> DoctorsScreen(
                                            doctorMessages = messages,
                                            onBookWithDoctor = { doc ->
                                                preselectedDoctor = doc
                                                showBookSheet = true
                                            },
                                            onContactDoctorIssue = { doc ->
                                                ticketRequest = TicketSheetRequest("DOCTOR", doc.name, "Doctor Alert", "HIGH")
                                            },
                                            onMarkMessageStatus = { msg, status ->
                                                viewModel.updateDoctorMessageStatus(msg, status)
                                            }
                                        )

                                        MainTab.SERIALS -> SerialsScreen(
                                            bookings = bookings,
                                            maskPatientData = prefs.maskPatientData,
                                            onBookNew = {
                                                preselectedDoctor = null
                                                showBookSheet = true
                                            },
                                            onUpdateStatus = { booking, s, ms ->
                                                viewModel.updateBookingStatus(booking, s, ms)
                                            }
                                        )

                                        MainTab.STORE -> StoreScreen(
                                            storeUpdates = storeUpdates,
                                            isBusy = isBusy,
                                            onAddUpdate = { t, c, i, st, q, p, n, done ->
                                                viewModel.addStoreUpdate(t, c, i, st, q, p, n, done)
                                            },
                                            onDeleteUpdate = { viewModel.deleteStoreUpdate(it) }
                                        )

                                        MainTab.HUB -> HubScreen(
                                            activeSection = hubSection,
                                            onSelectSection = { hubSection = it },
                                            userDisplayName = viewModel.userDisplayName,
                                            userEmail = viewModel.userEmail,
                                            prefs = prefs,
                                            campaigns = campaigns,
                                            tickets = tickets,
                                            privacyLogs = privacyLogs,
                                            isBusy = isBusy,
                                            onToggleTheme = { viewModel.toggleDarkTheme() },
                                            onOpenLanguage = { showLanguageSheet = true },
                                            onUpdatePrivacyFlag = { pm, mp, ss, al, detail ->
                                                viewModel.updatePrivacyFlag(pm, mp, ss, al, detail)
                                            },
                                            onEnablePin = { viewModel.enablePinLock(it) },
                                            onDisablePin = { viewModel.disablePinLock() },
                                            onLockNow = { viewModel.lockNow() },
                                            onCreateCampaign = { t, sub, pl, aud, b, cta, done ->
                                                viewModel.createAdCampaign(t, sub, pl, aud, b, cta, done)
                                            },
                                            onToggleCampaign = { viewModel.toggleCampaign(it) },
                                            onEndCampaign = { viewModel.endCampaign(it) },
                                            onOpenTicketSheet = { type, name, cat, prio ->
                                                ticketRequest = TicketSheetRequest(type, name, cat, prio)
                                            },
                                            onUpdateTicketStatus = { id, st ->
                                                viewModel.updateTicketStatus(id, st)
                                            },
                                            onSignOut = doSignOut
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (showLanguageSheet) {
                        LanguagePickerSheet(
                            currentCode = prefs.languageCode,
                            onSelect = { code, label -> viewModel.setLanguage(code, label) },
                            onDismiss = { showLanguageSheet = false }
                        )
                    }

                    if (showBookSheet) {
                        BookSerialSheet(
                            preselectedDoctor = preselectedDoctor,
                            isBusy = isBusy,
                            onConfirm = { doc, name, age, phone, date, slot, reason, urgency ->
                                viewModel.bookSerial(doc, name, age, phone, date, slot, reason, urgency) {
                                    showBookSheet = false
                                    activeTab = MainTab.SERIALS
                                }
                            },
                            onDismiss = { showBookSheet = false }
                        )
                    }

                    val req = ticketRequest
                    if (req != null) {
                        SupportTicketSheet(
                            initialTargetType = req.targetType,
                            initialTargetName = req.targetName,
                            initialCategory = req.category,
                            initialPriority = req.priority,
                            isBusy = isBusy,
                            onSubmit = { type, name, cat, prio, subj, desc, phone ->
                                viewModel.submitTicket(type, name, cat, prio, subj, desc, phone) {
                                    ticketRequest = null
                                    activeTab = MainTab.HUB
                                    hubSection = HubSection.IT_DESK
                                }
                            },
                            onDismiss = { ticketRequest = null }
                        )
                    }
                }
            }
        }
    }
}
