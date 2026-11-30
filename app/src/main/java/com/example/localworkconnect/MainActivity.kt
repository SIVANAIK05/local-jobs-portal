package com.example.localworkconnect

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.localworkconnect.data.UserManager
import com.example.localworkconnect.data.UserProfile
import com.example.localworkconnect.model.AppLanguage
import com.example.localworkconnect.model.KaamSetuStrings
import com.example.localworkconnect.model.LocalAppLanguage
import com.example.localworkconnect.model.LocalKaamSetuStrings
import com.example.localworkconnect.model.getStrings
import com.example.localworkconnect.ui.ActivityScreen
import com.example.localworkconnect.ui.KaamSetuBottomNav
import com.example.localworkconnect.ui.KaamSetuHeader
import com.example.localworkconnect.ui.KaamSetuRole
import com.example.localworkconnect.ui.KaamSetuSplashScreen
import com.example.localworkconnect.ui.KaamSetuTab
import com.example.localworkconnect.ui.ProfileLoginScreen
import com.example.localworkconnect.ui.UserProfileScreen
import com.example.localworkconnect.ui.theme.CreamBackground
import com.example.localworkconnect.ui.theme.ForestGreen
import com.example.localworkconnect.ui.theme.LocalWorkConnectTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class AppFlowState {
    SPLASH,
    LOGIN,
    MAIN
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LocalWorkConnectTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CreamBackground
                ) {
                    KaamSetuApp()
                }
            }
        }
    }
}

@Composable
fun KaamSetuApp() {
    val context = LocalContext.current.applicationContext
    val userManager = remember { UserManager(context) }
    var userProfile by remember { mutableStateOf(userManager.getProfile()) }

    var flowState by remember { mutableStateOf(AppFlowState.SPLASH) }
    var currentLanguage by remember { mutableStateOf(userProfile.language) }
    var currentRole by remember { mutableStateOf(userProfile.role) }
    val strings = remember(currentLanguage) { getStrings(currentLanguage) }

    val dbState = produceState<AppDatabase?>(initialValue = null) {
        withContext(Dispatchers.IO) {
            value = AppDatabase.getDatabase(context)
        }
    }

    val database = dbState.value
    if (database == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(
                    color = ForestGreen,
                    strokeWidth = 3.dp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Loading Local Job Connect...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ForestGreen
                )
            }
        }
        return
    }

    val workerDao = remember(database) { database.workerDao() }
    val jobDao = remember(database) { database.jobDao() }

    CompositionLocalProvider(
        LocalAppLanguage provides currentLanguage,
        LocalKaamSetuStrings provides strings
    ) {
        when (flowState) {
            // 1. On-Open Logo Splash Animation
            AppFlowState.SPLASH -> {
                KaamSetuSplashScreen(
                    strings = strings,
                    onAnimationFinished = {
                        flowState = if (userProfile.isLoggedIn) {
                            AppFlowState.MAIN
                        } else {
                            AppFlowState.LOGIN
                        }
                    }
                )
            }

            // 2. Profile Login / Initial Setup Screen
            AppFlowState.LOGIN -> {
                ProfileLoginScreen(
                    currentLanguage = currentLanguage,
                    onLanguageChange = { newLang ->
                        currentLanguage = newLang
                        userManager.updateLanguage(newLang)
                        userProfile = userManager.getProfile()
                    },
                    onLoginComplete = { name, phone, role, lang ->
                        userManager.saveProfile(name, phone, role, lang)
                        userProfile = userManager.getProfile()
                        currentLanguage = lang
                        currentRole = role
                        flowState = AppFlowState.MAIN
                    }
                )
            }

            // 3. Main Dashboard & Perspectives
            AppFlowState.MAIN -> {
                var selectedTab by remember { mutableStateOf(KaamSetuTab.HOME) }
                var subScreen by remember { mutableStateOf<String?>(null) }

                Scaffold(
                    topBar = {
                        KaamSetuHeader(
                            currentRole = currentRole,
                            onToggleRole = {
                                val nextRole = if (currentRole == KaamSetuRole.WORKER) {
                                    Toast.makeText(context, "Switched to ${strings.employerMode}", Toast.LENGTH_SHORT).show()
                                    KaamSetuRole.EMPLOYER
                                } else {
                                    Toast.makeText(context, "Switched to ${strings.workerMode}", Toast.LENGTH_SHORT).show()
                                    KaamSetuRole.WORKER
                                }
                                currentRole = nextRole
                                userManager.updateRole(nextRole)
                                userProfile = userManager.getProfile()
                                subScreen = null
                            },
                            currentLanguage = currentLanguage,
                            onLanguageChange = { newLang ->
                                currentLanguage = newLang
                                userManager.updateLanguage(newLang)
                                userProfile = userManager.getProfile()
                                Toast.makeText(context, "Language: ${newLang.nativeName}", Toast.LENGTH_SHORT).show()
                            },
                            strings = strings
                        )
                    },
                    bottomBar = {
                        KaamSetuBottomNav(
                            selectedTab = selectedTab,
                            onTabSelected = { tab ->
                                selectedTab = tab
                                subScreen = null
                            },
                            currentRole = currentRole,
                            strings = strings
                        )
                    },
                    containerColor = CreamBackground
                ) { paddingValues ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        AnimatedContent(
                            targetState = Triple(selectedTab, currentRole, subScreen),
                            transitionSpec = {
                                (slideInHorizontally(animationSpec = tween(280)) { w -> w / 5 } + fadeIn(animationSpec = tween(280)))
                                    .togetherWith(slideOutHorizontally(animationSpec = tween(220)) { w -> -w / 5 } + fadeOut(animationSpec = tween(220)))
                            },
                            label = "kaamsetu_screen"
                        ) { (tab, role, sub) ->
                            when {
                                sub == "post_job" -> PostJobScreen(
                                    jobDao = jobDao,
                                    strings = strings,
                                    currentLanguage = currentLanguage,
                                    defaultEmployerName = userProfile.name,
                                    defaultEmployerMobile = userProfile.phone,
                                    onBack = { subScreen = null }
                                )
                                sub == "search_workers" -> EmployerScreen(
                                    workerDao = workerDao,
                                    onBack = { subScreen = null }
                                )
                                sub == "find_jobs" -> FindJobsScreen(
                                    jobDao = jobDao,
                                    strings = strings,
                                    currentLanguage = currentLanguage,
                                    defaultWorkerName = userProfile.name,
                                    defaultWorkerMobile = userProfile.phone,
                                    onBack = { subScreen = null }
                                )
                                // Worker Home: Show Available Works
                                tab == KaamSetuTab.HOME && role == KaamSetuRole.WORKER -> WorkerDashboardScreen(
                                    jobDao = jobDao,
                                    strings = strings,
                                    currentLanguage = currentLanguage,
                                    userName = userProfile.name,
                                    userPhone = userProfile.phone,
                                    onNavigateToFindJobs = { subScreen = "find_jobs" },
                                    onNavigateToRegister = { selectedTab = KaamSetuTab.PROFILE }
                                )
                                // Employer Home: Overview & Quick Post Job
                                tab == KaamSetuTab.HOME && role == KaamSetuRole.EMPLOYER -> EmployerDashboardScreen(
                                    jobDao = jobDao,
                                    workerDao = workerDao,
                                    strings = strings,
                                    currentLanguage = currentLanguage,
                                    userName = userProfile.name,
                                    onNavigateToPostJob = { subScreen = "post_job" },
                                    onNavigateToWorkerSearch = { subScreen = "search_workers" }
                                )
                                // Worker Jobs Tab: Available Works Listing
                                tab == KaamSetuTab.JOBS && role == KaamSetuRole.WORKER -> FindJobsScreen(
                                    jobDao = jobDao,
                                    strings = strings,
                                    currentLanguage = currentLanguage,
                                    defaultWorkerName = userProfile.name,
                                    defaultWorkerMobile = userProfile.phone,
                                    onBack = { selectedTab = KaamSetuTab.HOME }
                                )
                                // Employer Jobs Tab: Post Job with Voice Assistant
                                tab == KaamSetuTab.JOBS && role == KaamSetuRole.EMPLOYER -> PostJobScreen(
                                    jobDao = jobDao,
                                    strings = strings,
                                    currentLanguage = currentLanguage,
                                    defaultEmployerName = userProfile.name,
                                    defaultEmployerMobile = userProfile.phone,
                                    onBack = { selectedTab = KaamSetuTab.HOME }
                                )
                                // Activity Tab: Applications (Worker) or Postings/Applicants (Employer)
                                tab == KaamSetuTab.ACTIVITY -> ActivityScreen(
                                    jobDao = jobDao,
                                    currentRole = currentRole,
                                    userProfile = userProfile,
                                    strings = strings,
                                    currentLanguage = currentLanguage,
                                    onNavigateToJobs = { selectedTab = KaamSetuTab.JOBS },
                                    onNavigateToPostJob = {
                                        if (currentRole == KaamSetuRole.EMPLOYER) {
                                            selectedTab = KaamSetuTab.JOBS
                                        } else {
                                            subScreen = "post_job"
                                        }
                                    }
                                )
                                // Profile Tab: User Profile & Option to Change Phone Number
                                tab == KaamSetuTab.PROFILE -> UserProfileScreen(
                                    userProfile = userProfile,
                                    strings = strings,
                                    currentLanguage = currentLanguage,
                                    onUpdatePhone = { newPhone ->
                                        userManager.updatePhone(newPhone)
                                        userProfile = userManager.getProfile()
                                    },
                                    onLanguageChange = { newLang ->
                                        currentLanguage = newLang
                                        userManager.updateLanguage(newLang)
                                        userProfile = userManager.getProfile()
                                    },
                                    onToggleRole = {
                                        val nextRole = if (currentRole == KaamSetuRole.WORKER) KaamSetuRole.EMPLOYER else KaamSetuRole.WORKER
                                        currentRole = nextRole
                                        userManager.updateRole(nextRole)
                                        userProfile = userManager.getProfile()
                                    },
                                    onLogout = {
                                        userManager.clearSession()
                                        userProfile = userManager.getProfile()
                                        flowState = AppFlowState.LOGIN
                                    },
                                    onBack = { selectedTab = KaamSetuTab.HOME }
                                )
                                else -> WorkerDashboardScreen(
                                    jobDao = jobDao,
                                    strings = strings,
                                    currentLanguage = currentLanguage,
                                    userName = userProfile.name,
                                    onNavigateToFindJobs = { subScreen = "find_jobs" },
                                    onNavigateToRegister = { selectedTab = KaamSetuTab.PROFILE }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
