package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.scale
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AuthState
import com.example.ui.components.ShakeDetectorEffect
import com.example.ui.components.openExternalUrl
import com.example.ui.components.vibrateOnShake
import com.example.ui.screens.AppDetailBottomSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.SignUpScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.screens.WelcomeOnboardingScreen
import com.example.ui.theme.AuraAmberWarning
import com.example.ui.theme.AuraCyanSecondary
import com.example.ui.theme.AuraDarkBackground
import com.example.ui.theme.AuraDarkSurface
import com.example.ui.theme.AuraTextMuted
import com.example.ui.theme.AuraTextPrimary
import com.example.ui.theme.AuraVioletPrimary
import com.example.ui.viewmodel.AuraStoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuraStoreApp(
    viewModel: AuraStoreViewModel = viewModel()
) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val filteredApps by viewModel.filteredApps.collectAsStateWithLifecycle()
    val updateApps by viewModel.updateApps.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val availableApps by viewModel.availableApps.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val downloadStatusMap by viewModel.downloadStatusMap.collectAsStateWithLifecycle()
    val selectedApp by viewModel.selectedApp.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val auraStoreApp by viewModel.auraStoreAppItem.collectAsStateWithLifecycle()
    val repositories by viewModel.repositories.collectAsStateWithLifecycle()
    val showAddRepoDialog by viewModel.showAddRepoDialog.collectAsStateWithLifecycle()
    val showCreateAccountDialog by viewModel.showCreateAccountDialog.collectAsStateWithLifecycle()
    val showWelcomeOnboarding by viewModel.showWelcomeOnboarding.collectAsStateWithLifecycle()
    val newlyRegisteredName by viewModel.newlyRegisteredName.collectAsStateWithLifecycle()
    val showInstallPermissionDialog by viewModel.showInstallPermissionDialog.collectAsStateWithLifecycle()
    val showSecurityNoticeDialog by viewModel.showSecurityNoticeDialog.collectAsStateWithLifecycle()
    val showClientUpdateDialog by viewModel.showClientUpdateDialog.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var isProfileSettingsOpen by rememberSaveable { mutableStateOf(false) }
    var showBugReportDialog by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    ShakeDetectorEffect(enabled = !showBugReportDialog) {
        showBugReportDialog = true
        vibrateOnShake(context)
    }

    // Check if welcome onboarding is pending when entering Aura Store (after signup wizard closes)
    LaunchedEffect(authState, showCreateAccountDialog) {
        if (authState !is AuthState.LoggedOut && !showCreateAccountDialog) {
            viewModel.showWelcomeOnboardingIfPending()
        }
    }

    // Re-check installed apps on lifecycle ON_RESUME (e.g. returning from APK installer)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.checkInstalledStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = authState is AuthState.LoggedOut,
            transitionSpec = {
                (fadeIn(animationSpec = tween(320, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.96f, animationSpec = tween(320, easing = FastOutSlowInEasing)))
                    .togetherWith(fadeOut(animationSpec = tween(220)))
            },
            label = "auth_root_transition"
        ) { isLoggedOut ->
            if (isLoggedOut) {
                AuthScreen(
                    onSignIn = { email, pass, callback ->
                        viewModel.signInWithEmail(email, pass, callback)
                    },
                    onIncognitoClick = {
                        viewModel.proceedIncognito()
                    },
                    onCreateAccountClick = {
                        viewModel.openCreateAccountDialog()
                    }
                )
            } else {
                // Return to Store tab on Back press when on secondary tabs
                BackHandler(
                    enabled = selectedTab != 0 &&
                        !isProfileSettingsOpen &&
                        !showCreateAccountDialog &&
                        !showWelcomeOnboarding &&
                        !showClientUpdateDialog &&
                        !showBugReportDialog &&
                        selectedApp == null &&
                        !showAddRepoDialog &&
                        !showInstallPermissionDialog
                ) {
                    selectedTab = 0
                }

                Scaffold(
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            tonalElevation = 3.dp
                        ) {
                            // TAB 0: Store
                            val storeIconScale by animateFloatAsState(
                                targetValue = if (selectedTab == 0) 1.08f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "tab_store_scale"
                            )
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = {
                                    selectedTab = 0
                                    isProfileSettingsOpen = false
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == 0) Icons.Filled.Store else Icons.Outlined.Store,
                                        contentDescription = "Store",
                                        modifier = Modifier.scale(storeIconScale)
                                    )
                                },
                                label = { Text("Store", fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                                ),
                                modifier = Modifier.testTag("tab_store")
                            )

                            // TAB 1: Aggiornamenti
                            val updatesIconScale by animateFloatAsState(
                                targetValue = if (selectedTab == 1) 1.08f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "tab_updates_scale"
                            )
                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = {
                                    selectedTab = 1
                                    isProfileSettingsOpen = false
                                },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            androidx.compose.animation.AnimatedVisibility(
                                                visible = updateApps.isNotEmpty(),
                                                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                                                exit = scaleOut() + fadeOut()
                                            ) {
                                                Badge(
                                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                                ) {
                                                    Text("${updateApps.size}")
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selectedTab == 1) Icons.Filled.SystemUpdate else Icons.Outlined.SystemUpdate,
                                            contentDescription = "Aggiornamenti",
                                            modifier = Modifier.scale(updatesIconScale)
                                        )
                                    }
                                },
                                label = { Text("Aggiornamenti", fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                                ),
                                modifier = Modifier.testTag("tab_updates")
                            )

                            // TAB 2: Profilo
                            val profileIconScale by animateFloatAsState(
                                targetValue = if (selectedTab == 2) 1.08f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "tab_profile_scale"
                            )
                            NavigationBarItem(
                                selected = selectedTab == 2,
                                onClick = {
                                    if (selectedTab == 2) {
                                        isProfileSettingsOpen = false
                                    } else {
                                        selectedTab = 2
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == 2) Icons.Filled.Person else Icons.Outlined.Person,
                                        contentDescription = "Profilo",
                                        modifier = Modifier.scale(profileIconScale)
                                    )
                                },
                                label = { Text("Profilo", fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                                ),
                                modifier = Modifier.testTag("tab_profile")
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                val forward = targetState > initialState
                                (fadeIn(animationSpec = tween(260, easing = FastOutSlowInEasing)) +
                                    slideInHorizontally(animationSpec = tween(260, easing = FastOutSlowInEasing)) {
                                        if (forward) it / 5 else -it / 5
                                    }) togetherWith
                                (fadeOut(animationSpec = tween(180)) +
                                    slideOutHorizontally(animationSpec = tween(220, easing = FastOutSlowInEasing)) {
                                        if (forward) -it / 6 else it / 6
                                    })
                            },
                            label = "tab_navigation_animation"
                        ) { targetTab ->
                            when (targetTab) {
                                0 -> HomeScreen(
                                    apps = filteredApps,
                                    isLoading = isLoading,
                                    errorMessage = errorMessage,
                                    searchQuery = searchQuery,
                                    onSearchQueryChange = { viewModel.onSearchQueryChanged(it) },
                                    selectedCategory = selectedCategory,
                                    onCategorySelect = { viewModel.onCategorySelected(it) },
                                    downloadStatusMap = downloadStatusMap,
                                    onAppClick = { viewModel.selectApp(it) },
                                    onInstallClick = { viewModel.downloadAndInstall(it) },
                                    onLaunchClick = { viewModel.launchInstalledApp(it.appData.apk.packageName) },
                                    onRefresh = { viewModel.loadApps() }
                                )
                                1 -> UpdatesScreen(
                                    updateApps = updateApps,
                                    installedApps = installedApps,
                                    availableApps = availableApps,
                                    downloadStatusMap = downloadStatusMap,
                                    isLoading = isLoading,
                                    onAppClick = { viewModel.selectApp(it) },
                                    onInstallClick = { viewModel.downloadAndInstall(it) },
                                    onLaunchClick = { viewModel.launchInstalledApp(it.appData.apk.packageName) },
                                    onRefresh = { viewModel.loadApps() }
                                )
                                2 -> ProfileScreen(
                                    authState = authState,
                                    themeMode = themeMode,
                                    onThemeModeSelected = { viewModel.setThemeMode(it) },
                                    repositories = repositories,
                                    onAddRepoClick = { viewModel.openAddRepoDialog() },
                                    onDeleteRepoClick = { viewModel.removeExternalRepository(it) },
                                    auraStoreApp = auraStoreApp,
                                    downloadStatusMap = downloadStatusMap,
                                    onAppClick = { viewModel.selectApp(it) },
                                    onInstallClick = { viewModel.downloadAndInstall(it) },
                                    onLaunchClick = { viewModel.launchInstalledApp(it) },
                                    onSignOut = { viewModel.signOut() },
                                    onCreateAccountClick = { viewModel.openCreateAccountDialog() },
                                    onManageInstallPermissions = { viewModel.openInstallPermissionSettings() },
                                    isSettingsOpen = isProfileSettingsOpen,
                                    onSettingsOpenChange = { isProfileSettingsOpen = it }
                                )
                            }
                        }
                    }
                }
            }
        }

        // App Detail Sheet
        selectedApp?.let { currentApp ->
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            AppDetailBottomSheet(
                app = currentApp,
                downloadStatus = downloadStatusMap[currentApp.appData.apk.packageName],
                onDismiss = { viewModel.clearSelectedApp() },
                onInstallClick = { viewModel.downloadAndInstall(currentApp) },
                onLaunchClick = { viewModel.launchInstalledApp(currentApp.appData.apk.packageName) },
                sheetState = sheetState
            )
        }

        // Add External Repository Dialog
        if (showAddRepoDialog) {
            var inputName by remember { mutableStateOf("") }
            var inputUrl by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { viewModel.dismissAddRepoDialog() },
                title = {
                    Text(
                        text = "Aggiungi Repository Esterno",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                text = {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.animateContentSize(spring())
                    ) {
                        Text(
                            text = "Sono supportati esclusivamente i repository creati appositamente per Aura Store che seguono la struttura e lo schema ufficiale (JSON / Git). I repository esterni non sono controllati da Aura e sono da usare a proprio rischio.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        OutlinedTextField(
                            value = inputName,
                            onValueChange = { inputName = it },
                            label = { Text("Nome Repository") },
                            placeholder = { Text("Es. Repo App X") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_repo_name")
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(8.dp))
                        OutlinedTextField(
                            value = inputUrl,
                            onValueChange = { inputUrl = it },
                            label = { Text("URL Repository") },
                            placeholder = { Text("https://github.com/x/repo, https://example.com/repo") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_repo_url")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (inputName.isNotBlank() && inputUrl.isNotBlank()) {
                                viewModel.addExternalRepository(inputName, inputUrl)
                            }
                        },
                        enabled = inputName.isNotBlank() && inputUrl.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("btn_confirm_add_repo")
                    ) {
                        Text("Aggiungi", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissAddRepoDialog() }) {
                        Text("Annulla", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(28.dp)
            )
        }

        // First-Time Launch Official Version Security Dialog
        if (showSecurityNoticeDialog && authState !is AuthState.LoggedOut && !showCreateAccountDialog && !showWelcomeOnboarding) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissSecurityNoticeDialog() },
                icon = {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "Versione Verificata",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                },
                title = {
                    Text(
                        text = "Versione Ufficiale Aura Store",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Text(
                        text = "Questa è la versione ufficiale di Aura Store distribuita attraverso i canali ufficiali di Aura Studio Italia.\n\nSe l'applicazione è stata scaricata da fonti terze non verificate, potrebbe essere stata modificata e non garantire la massima sicurezza.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.dismissSecurityNoticeDialog() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.testTag("btn_security_notice_confirm")
                    ) {
                        Text("Ho Capito • Continua", fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(28.dp)
            )
        }

        // Startup Client Update Available Dialog
        if (
            showClientUpdateDialog &&
            authState !is AuthState.LoggedOut &&
            !showCreateAccountDialog &&
            !showWelcomeOnboarding &&
            !showSecurityNoticeDialog
        ) {
            val remoteVersion = auraStoreApp?.appData?.version?.takeIf { it.isNotBlank() }
            AlertDialog(
                onDismissRequest = { viewModel.dismissClientUpdateDialog() },
                icon = {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = "Aggiornamento disponibile",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                },
                title = {
                    Text(
                        text = "Aggiornamento Disponibile",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    val versionPrefix = if (remoteVersion != null) {
                        "È disponibile una nuova versione di Aura Store (v$remoteVersion). "
                    } else {
                        "È disponibile una nuova versione di Aura Store. "
                    }
                    Text(
                        text = "${versionPrefix}Vuoi aprire le Impostazioni per scaricare e installare l'aggiornamento?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.dismissClientUpdateDialog()
                            isProfileSettingsOpen = true
                            selectedTab = 2
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.testTag("btn_client_update_now")
                    ) {
                        Text("Aggiorna", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { viewModel.dismissClientUpdateDialog() },
                        modifier = Modifier.testTag("btn_client_update_later")
                    ) {
                        Text(
                            text = "Più tardi",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(28.dp)
            )
        }

        // Install Permission Dialog
        if (showInstallPermissionDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissInstallPermissionDialog() },
                title = { Text("Permesso di Installazione Richiesto", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
                text = {
                    Text(
                        text = "Per installare l'APK scaricato, devi consentire ad Aura Store di installare app da origini sconosciute nelle Impostazioni di Android.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.openInstallPermissionSettings() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Text("Apri Impostazioni", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissInstallPermissionDialog() }) {
                        Text("Annulla", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(28.dp)
            )
        }

        // Welcome Onboarding Screen (Full Screen after account creation when entering Aura Store)
        AnimatedVisibility(
            visible = showWelcomeOnboarding && !showCreateAccountDialog,
            enter = slideInVertically(
                initialOffsetY = { fullHeight -> fullHeight },
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(durationMillis = 320)),
            exit = slideOutVertically(
                targetOffsetY = { fullHeight -> fullHeight },
                animationSpec = tween(durationMillis = 340, easing = FastOutLinearInEasing)
            ) + fadeOut(animationSpec = tween(durationMillis = 240))
        ) {
            val userDisplayName = (authState as? AuthState.LoggedIn)?.nome ?: newlyRegisteredName
            WelcomeOnboardingScreen(
                userName = userDisplayName,
                onStartClick = {
                    viewModel.dismissWelcomeOnboarding()
                }
            )
        }

        // Single Root Create Account Screen with Android-style horizontal slide transition
        // Mounted at root so authState transitions from LoggedOut -> LoggedIn do NOT reset Step 3!
        AnimatedVisibility(
            visible = showCreateAccountDialog,
            enter = slideInHorizontally(
                initialOffsetX = { fullWidth -> fullWidth },
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(durationMillis = 280)),
            exit = slideOutHorizontally(
                targetOffsetX = { fullWidth -> fullWidth },
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(durationMillis = 240))
        ) {
            SignUpScreen(
                onNavigateBack = { viewModel.dismissCreateAccountDialog() },
                onCreateAccount = { nome, cognome, email, pass, callback ->
                    viewModel.createAccount(nome, cognome, email, pass, callback)
                },
                onFinishedAccountCreation = { _ ->
                    viewModel.dismissCreateAccountDialog()
                    viewModel.showWelcomeOnboardingIfPending()
                },
                onSendAnonymousPing = {
                    viewModel.sendAnonymousPing()
                }
            )
        }

        // Shake-to-Report Bug Dialog (accessible anywhere in the app)
        if (showBugReportDialog) {
            AlertDialog(
                onDismissRequest = { showBugReportDialog = false },
                icon = {
                    Icon(
                        imageVector = Icons.Default.BugReport,
                        contentDescription = "Segnala un bug",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                },
                title = {
                    Text(
                        text = "Segnala un Bug",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Text(
                        text = "Hai scosso il dispositivo. Vuoi segnalare un bug o un problema riscontrato nell'applicazione?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showBugReportDialog = false
                            openExternalUrl(context, "https://support.aurastudioitalia.it")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.testTag("btn_bug_report_yes")
                    ) {
                        Text("Sì", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showBugReportDialog = false },
                        modifier = Modifier.testTag("btn_bug_report_no")
                    ) {
                        Text(
                            text = "No",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(28.dp)
            )
        }
    }
}
