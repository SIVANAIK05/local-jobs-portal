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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localworkconnect.ui.KaamSetuBottomNav
import com.example.localworkconnect.ui.KaamSetuHeader
import com.example.localworkconnect.ui.KaamSetuRole
import com.example.localworkconnect.ui.KaamSetuTab
import com.example.localworkconnect.ui.theme.CreamBackground
import com.example.localworkconnect.ui.theme.ForestGreen
import com.example.localworkconnect.ui.theme.LocalWorkConnectTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LocalWorkConnectTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CreamBackground
                ) {
                    LocalWorkConnectScreen()
                }
            }
        }
    }
}

@Composable
fun LocalWorkConnectScreen() {
    val context = LocalContext.current.applicationContext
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
                    text = "Loading KaamSetu...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ForestGreen
                )
            }
        }
        return
    }

    val workerDao = remember(database) { database.workerDao() }
    val jobDao = remember(database) { database.jobDao() }

    var currentRole by remember { mutableStateOf(KaamSetuRole.WORKER) }
    var selectedTab by remember { mutableStateOf(KaamSetuTab.HOME) }
    var subScreen by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            KaamSetuHeader(
                currentRole = currentRole,
                onToggleRole = {
                    val nextRole = if (currentRole == KaamSetuRole.WORKER) {
                        Toast.makeText(context, "Switched to Employer mode", Toast.LENGTH_SHORT).show()
                        KaamSetuRole.EMPLOYER
                    } else {
                        Toast.makeText(context, "Switched to Worker mode", Toast.LENGTH_SHORT).show()
                        KaamSetuRole.WORKER
                    }
                    currentRole = nextRole
                    subScreen = null
                }
            )
        },
        bottomBar = {
            KaamSetuBottomNav(
                selectedTab = selectedTab,
                onTabSelected = { tab ->
                    selectedTab = tab
                    subScreen = null
                },
                currentRole = currentRole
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
                        onBack = { subScreen = null }
                    )
                    sub == "search_workers" -> EmployerScreen(
                        workerDao = workerDao,
                        onBack = { subScreen = null }
                    )
                    sub == "register_worker" -> WorkerScreen(
                        workerDao = workerDao,
                        onBack = { subScreen = null }
                    )
                    sub == "find_jobs" -> FindJobsScreen(
                        jobDao = jobDao,
                        onBack = { subScreen = null }
                    )
                    tab == KaamSetuTab.HOME && role == KaamSetuRole.WORKER -> WorkerDashboardScreen(
                        jobDao = jobDao,
                        onNavigateToFindJobs = { subScreen = "find_jobs" },
                        onNavigateToRegister = { subScreen = "register_worker" }
                    )
                    tab == KaamSetuTab.HOME && role == KaamSetuRole.EMPLOYER -> EmployerDashboardScreen(
                        jobDao = jobDao,
                        workerDao = workerDao,
                        onNavigateToPostJob = { subScreen = "post_job" },
                        onNavigateToWorkerSearch = { subScreen = "search_workers" }
                    )
                    tab == KaamSetuTab.JOBS && role == KaamSetuRole.WORKER -> FindJobsScreen(
                        jobDao = jobDao,
                        onBack = { selectedTab = KaamSetuTab.HOME }
                    )
                    tab == KaamSetuTab.JOBS && role == KaamSetuRole.EMPLOYER -> PostJobScreen(
                        jobDao = jobDao,
                        onBack = { selectedTab = KaamSetuTab.HOME }
                    )
                    tab == KaamSetuTab.ACTIVITY -> EmployerScreen(
                        workerDao = workerDao,
                        onBack = { selectedTab = KaamSetuTab.HOME }
                    )
                    tab == KaamSetuTab.PROFILE -> WorkerScreen(
                        workerDao = workerDao,
                        onBack = { selectedTab = KaamSetuTab.HOME }
                    )
                    else -> WorkerDashboardScreen(
                        jobDao = jobDao,
                        onNavigateToFindJobs = { subScreen = "find_jobs" },
                        onNavigateToRegister = { subScreen = "register_worker" }
                    )
                }
            }
        }
    }
}
