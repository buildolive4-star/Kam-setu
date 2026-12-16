package com.example.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.AdvancedFiltersScreen
import com.example.ui.screens.ApplyForJobScreen
import com.example.ui.screens.DirectHrContactScreen
import com.example.ui.screens.HelpAndSupportScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.JobAlertsScreen
import com.example.ui.screens.JobDetailsScreen
import com.example.ui.screens.JobSearchResultsScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.screens.LoginOtpScreen
import com.example.ui.screens.MyApplicationsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileDashboardScreen
import com.example.ui.screens.ProfileSetupScreen
import com.example.ui.screens.ResumeBuilderScreen
import com.example.ui.screens.SavedJobsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueContainer
import com.example.ui.theme.PureWhite
import com.example.util.AppStrings
import com.example.viewmodel.KaamSetuViewModel

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LANGUAGE_ONBOARDING = "language_onboarding"
    const val LOGIN = "login"
    const val PROFILE_SETUP = "profile_setup"

    const val HOME = "home"
    const val SEARCH_JOBS = "search_jobs"
    const val SAVED_JOBS = "saved_jobs"
    const val APPLICATIONS = "applications"
    const val PROFILE = "profile"

    const val FILTERS = "filters"
    const val JOB_DETAIL = "job_detail/{jobId}"
    const val APPLY_JOB = "apply_job/{jobId}"
    const val DIRECT_HR = "direct_hr/{jobId}"
    const val RESUME_BUILDER = "resume_builder"
    const val EDIT_PROFILE = "edit_profile"
    const val JOB_ALERTS = "job_alerts"
    const val NOTIFICATIONS = "notifications"
    const val HELP_SUPPORT = "help_support"
    const val SETTINGS = "settings"
    const val LANGUAGE_SETTINGS = "language_settings"

    fun jobDetail(jobId: String) = "job_detail/$jobId"
    fun applyJob(jobId: String) = "apply_job/$jobId"
    fun directHr(jobId: String) = "direct_hr/$jobId"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)

@Composable
fun KaamSetuApp(
    viewModel: KaamSetuViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val strings = AppStrings.forLanguage(uiState.settings.language)

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    val bottomTabs = listOf(
        BottomNavTab(Routes.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home),
        BottomNavTab(Routes.SEARCH_JOBS, strings.navSearch, Icons.Filled.Search, Icons.Outlined.Search),
        BottomNavTab(
            Routes.SAVED_JOBS,
            strings.navSaved,
            Icons.Filled.Bookmark,
            Icons.Outlined.BookmarkBorder,
            badgeCount = uiState.savedJobIds.size
        ),
        BottomNavTab(
            Routes.APPLICATIONS,
            strings.navApplications,
            Icons.Filled.Assignment,
            Icons.Outlined.Assignment,
            badgeCount = uiState.applications.size
        ),
        BottomNavTab(Routes.PROFILE, strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person)
    )

    val showBottomNav = currentRoute in setOf(
        Routes.HOME,
        Routes.SEARCH_JOBS,
        Routes.SAVED_JOBS,
        Routes.APPLICATIONS,
        Routes.PROFILE
    )

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedScreen = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = if (showBottomNav) WindowInsets(0) else ScaffoldDefaults.contentWindowInsets,
            bottomBar = {
                if (showBottomNav && !isExpandedScreen) {
                    NavigationBar(
                        containerColor = PureWhite,
                        tonalElevation = 6.dp
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (tab.badgeCount > 0) {
                                                Badge(containerColor = BrandBlue) {
                                                    Text("${tab.badgeCount}")
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    }
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BrandBlue,
                                    selectedTextColor = BrandBlue,
                                    indicatorColor = BrandBlueContainer
                                ),
                                modifier = Modifier.testTag("bottom_nav_${tab.route}")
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
                if (showBottomNav && isExpandedScreen) {
                    NavigationRail(containerColor = PureWhite) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.SPLASH,
                        enterTransition = { fadeIn() },
                        exitTransition = { fadeOut() }
                    ) {
                        // 01 – SPLASH
                        composable(Routes.SPLASH) {
                            SplashScreen(
                                isDataReady = !uiState.isLoading,
                                onSplashFinished = {
                                    val s = uiState.settings
                                    val dest = when {
                                        !s.hasCompletedOnboarding -> Routes.ONBOARDING
                                        !s.hasSelectedLanguage -> Routes.LANGUAGE_ONBOARDING
                                        !s.isLoggedIn -> Routes.LOGIN
                                        !s.hasCompletedProfileSetup -> Routes.PROFILE_SETUP
                                        else -> Routes.HOME
                                    }
                                    navController.navigate(dest) {
                                        popUpTo(Routes.SPLASH) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 02 – ONBOARDING
                        composable(Routes.ONBOARDING) {
                            OnboardingScreen(
                                onComplete = {
                                    viewModel.completeOnboarding()
                                    val next = if (uiState.settings.hasSelectedLanguage) Routes.LOGIN else Routes.LANGUAGE_ONBOARDING
                                    navController.navigate(next) {
                                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 03 – LANGUAGE SELECTION (Onboarding)
                        composable(Routes.LANGUAGE_ONBOARDING) {
                            LanguageSelectionScreen(
                                currentLanguage = uiState.settings.language,
                                onConfirmLanguage = { lang ->
                                    viewModel.selectLanguage(lang, markCompleted = true)
                                    val next = if (uiState.settings.isLoggedIn) Routes.HOME else Routes.LOGIN
                                    navController.navigate(next) {
                                        popUpTo(Routes.LANGUAGE_ONBOARDING) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 04 – LOGIN / OTP
                        composable(Routes.LOGIN) {
                            LoginOtpScreen(
                                initialMobile = uiState.profile.mobileNumber,
                                onOtpVerified = { mobile ->
                                    viewModel.completeOtpLogin(mobile)
                                    val next = if (uiState.settings.hasCompletedProfileSetup) Routes.HOME else Routes.PROFILE_SETUP
                                    navController.navigate(next) {
                                        popUpTo(Routes.LOGIN) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 05 – PROFILE SETUP
                        composable(Routes.PROFILE_SETUP) {
                            ProfileSetupScreen(
                                initialProfile = uiState.profile,
                                isEditMode = false,
                                onSaveProfile = { updated ->
                                    viewModel.saveProfileSetup(updated, markSetupComplete = true)
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.PROFILE_SETUP) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 06 – HOME DASHBOARD
                        composable(Routes.HOME) {
                            HomeDashboardScreen(
                                uiState = uiState,
                                onSearchSubmit = { query ->
                                    viewModel.updateSearchQuery(query)
                                    navigateToTab(Routes.SEARCH_JOBS)
                                },
                                onOpenSearch = { navigateToTab(Routes.SEARCH_JOBS) },
                                onOpenFilters = { navController.navigate(Routes.FILTERS) },
                                onSelectCategory = { cat ->
                                    viewModel.applyQuickCategory(cat)
                                    navigateToTab(Routes.SEARCH_JOBS)
                                },
                                onSelectPreference = { pref ->
                                    viewModel.applyPreferenceShortcut(pref)
                                    navigateToTab(Routes.SEARCH_JOBS)
                                },
                                onSelectCompany = { comp ->
                                    viewModel.applyCompanyShortcut(comp)
                                    navigateToTab(Routes.SEARCH_JOBS)
                                },
                                onOpenJobDetail = { jobId ->
                                    navController.navigate(Routes.jobDetail(jobId))
                                },
                                onApplyJob = { jobId ->
                                    navController.navigate(Routes.applyJob(jobId))
                                },
                                onToggleSaveJob = viewModel::toggleSaveJob,
                                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                onOpenProfile = { navigateToTab(Routes.PROFILE) },
                                onOpenResumeBuilder = { navController.navigate(Routes.RESUME_BUILDER) },
                                onOpenJobAlerts = { navController.navigate(Routes.JOB_ALERTS) },
                                onChangeLocation = viewModel::updateUserCityAndLocality
                            )
                        }

                        // 07 – JOB SEARCH RESULTS
                        composable(Routes.SEARCH_JOBS) {
                            JobSearchResultsScreen(
                                uiState = uiState,
                                onQueryChange = viewModel::updateSearchQuery,
                                onSortChange = viewModel::updateSortOption,
                                onOpenFilters = { navController.navigate(Routes.FILTERS) },
                                onClearFilters = viewModel::clearFilters,
                                onLoadMore = viewModel::loadMoreSearchResults,
                                onOpenJobDetail = { id -> navController.navigate(Routes.jobDetail(id)) },
                                onApplyJob = { id -> navController.navigate(Routes.applyJob(id)) },
                                onToggleSaveJob = viewModel::toggleSaveJob
                            )
                        }

                        // 08 – ADVANCED FILTERS
                        composable(Routes.FILTERS) {
                            AdvancedFiltersScreen(
                                currentFilters = uiState.filters,
                                allJobs = uiState.allJobs,
                                onBack = { navController.popBackStack() },
                                onApplyFilters = { filters ->
                                    viewModel.updateFilters(filters)
                                    navController.popBackStack()
                                    navigateToTab(Routes.SEARCH_JOBS)
                                }
                            )
                        }

                        // 09 – JOB DETAILS
                        composable(
                            route = Routes.JOB_DETAIL,
                            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
                        ) { entry ->
                            val jobId = entry.arguments?.getString("jobId").orEmpty()
                            val job = uiState.allJobs.firstOrNull { it.id == jobId } ?: uiState.allJobs.first()
                            JobDetailsScreen(
                                job = job,
                                isSaved = uiState.savedJobIds.contains(job.id),
                                isApplied = uiState.isJobApplied(job.id),
                                onBack = { navController.popBackStack() },
                                onToggleSave = { viewModel.toggleSaveJob(job.id) },
                                onApplyNow = { navController.navigate(Routes.applyJob(job.id)) },
                                onOpenDirectHr = { navController.navigate(Routes.directHr(job.id)) },
                                onShowMessage = viewModel::showMessage
                            )
                        }

                        // 10 – APPLY FOR JOB
                        composable(
                            route = Routes.APPLY_JOB,
                            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
                        ) { entry ->
                            val jobId = entry.arguments?.getString("jobId").orEmpty()
                            val job = uiState.allJobs.firstOrNull { it.id == jobId } ?: uiState.allJobs.first()
                            ApplyForJobScreen(
                                job = job,
                                profile = uiState.profile,
                                resume = uiState.resume,
                                onBack = { navController.popBackStack() },
                                onOpenResumeBuilder = { navController.navigate(Routes.RESUME_BUILDER) },
                                onSubmitSuccess = { resumeLabel ->
                                    viewModel.submitJobApplication(job, resumeLabel)
                                },
                                onGoToApplications = {
                                    navController.popBackStack(Routes.HOME, inclusive = false)
                                    navigateToTab(Routes.APPLICATIONS)
                                }
                            )
                        }

                        // 11 – MY APPLICATIONS
                        composable(Routes.APPLICATIONS) {
                            MyApplicationsScreen(
                                applications = uiState.applications,
                                onOpenJobDetail = { id -> navController.navigate(Routes.jobDetail(id)) },
                                onOpenDirectHr = { id -> navController.navigate(Routes.directHr(id)) },
                                onAdvanceDemoStatus = viewModel::advanceDemoApplicationStatus,
                                onExploreJobs = { navigateToTab(Routes.SEARCH_JOBS) }
                            )
                        }

                        // 12 – SAVED JOBS
                        composable(Routes.SAVED_JOBS) {
                            SavedJobsScreen(
                                uiState = uiState,
                                onOpenJobDetail = { id -> navController.navigate(Routes.jobDetail(id)) },
                                onApplyJob = { id -> navController.navigate(Routes.applyJob(id)) },
                                onToggleSaveJob = viewModel::toggleSaveJob,
                                onExploreJobs = { navigateToTab(Routes.SEARCH_JOBS) }
                            )
                        }

                        // 13 – DIRECT HR CONTACT
                        composable(
                            route = Routes.DIRECT_HR,
                            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
                        ) { entry ->
                            val jobId = entry.arguments?.getString("jobId").orEmpty()
                            val job = uiState.allJobs.firstOrNull { it.id == jobId } ?: uiState.allJobs.first()
                            DirectHrContactScreen(
                                job = job,
                                onBack = { navController.popBackStack() },
                                onApplyInstead = { navController.navigate(Routes.applyJob(job.id)) },
                                onShowMessage = viewModel::showMessage
                            )
                        }

                        // 14 – RESUME BUILDER
                        composable(Routes.RESUME_BUILDER) {
                            ResumeBuilderScreen(
                                resume = uiState.resume,
                                onBack = { navController.popBackStack() },
                                onSaveResume = viewModel::saveResume,
                                onAttachUploadedResume = viewModel::attachUploadedResume,
                                onShowMessage = viewModel::showMessage
                            )
                        }

                        // 15 – PROFILE DASHBOARD
                        composable(Routes.PROFILE) {
                            ProfileDashboardScreen(
                                uiState = uiState,
                                onEditProfile = { navController.navigate(Routes.EDIT_PROFILE) },
                                onUpdateResume = { navController.navigate(Routes.RESUME_BUILDER) },
                                onManageAlerts = { navController.navigate(Routes.JOB_ALERTS) },
                                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                onOpenHelp = { navController.navigate(Routes.HELP_SUPPORT) },
                                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                                onPhotoSelected = viewModel::updateUserPhotoUri
                            )
                        }

                        // Edit Profile (reuses ProfileSetupScreen)
                        composable(Routes.EDIT_PROFILE) {
                            ProfileSetupScreen(
                                initialProfile = uiState.profile,
                                isEditMode = true,
                                onBack = { navController.popBackStack() },
                                onSaveProfile = { updated ->
                                    viewModel.saveProfileSetup(updated, markSetupComplete = true)
                                    navController.popBackStack()
                                }
                            )
                        }

                        // 16 – JOB ALERTS
                        composable(Routes.JOB_ALERTS) {
                            JobAlertsScreen(
                                alerts = uiState.alerts,
                                settings = uiState.settings,
                                onBack = { navController.popBackStack() },
                                onCreateAlert = viewModel::addJobAlert,
                                onToggleAlert = viewModel::toggleJobAlertActive,
                                onDeleteAlert = viewModel::deleteJobAlert,
                                onUpdateNotifPrefs = { push, wa, daily ->
                                    viewModel.updateNotificationPrefs(push = push, whatsapp = wa, dailyDigest = daily)
                                }
                            )
                        }

                        // 17 – NOTIFICATIONS
                        composable(Routes.NOTIFICATIONS) {
                            NotificationsScreen(
                                notifications = uiState.notifications,
                                onBack = { navController.popBackStack() },
                                onMarkAllRead = viewModel::markAllNotificationsRead,
                                onNotificationClick = { notif ->
                                    viewModel.markNotificationRead(notif.id)
                                    if (notif.relatedJobId != null) {
                                        navController.navigate(Routes.jobDetail(notif.relatedJobId))
                                    } else {
                                        navigateToTab(Routes.PROFILE)
                                    }
                                }
                            )
                        }

                        // 18 – HELP & SUPPORT
                        composable(Routes.HELP_SUPPORT) {
                            HelpAndSupportScreen(
                                onBack = { navController.popBackStack() },
                                onShowMessage = viewModel::showMessage
                            )
                        }

                        // 19 – SETTINGS
                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                settings = uiState.settings,
                                currentMobile = uiState.profile.mobileNumber,
                                onBack = { navController.popBackStack() },
                                onOpenLanguage = { navController.navigate(Routes.LANGUAGE_SETTINGS) },
                                onUpdateNotifPrefs = { push, wa, email ->
                                    viewModel.updateNotificationPrefs(push = push, whatsapp = wa, email = email)
                                },
                                onUpdatePrivacyPrefs = viewModel::updatePrivacyPrefs,
                                onChangeMobileNumber = viewModel::changeMobileNumber,
                                onLogout = {
                                    viewModel.logout()
                                    navController.navigate(Routes.LOGIN) {
                                        popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                                    }
                                },
                                onDeleteAccount = {
                                    viewModel.deleteAccount()
                                    navController.navigate(Routes.ONBOARDING) {
                                        popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // Language Switcher from Settings
                        composable(Routes.LANGUAGE_SETTINGS) {
                            LanguageSelectionScreen(
                                currentLanguage = uiState.settings.language,
                                showBackButton = true,
                                onBack = { navController.popBackStack() },
                                onConfirmLanguage = { lang ->
                                    viewModel.selectLanguage(lang, markCompleted = true)
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private object ScaffoldDefaults {
    val contentWindowInsets: WindowInsets
        @Composable get() = androidx.compose.material3.ScaffoldDefaults.contentWindowInsets
}
