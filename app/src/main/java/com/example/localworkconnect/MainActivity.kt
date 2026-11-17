package com.example.localworkconnect

import android.os.Bundle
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localworkconnect.ui.AppPerspective
import com.example.localworkconnect.ui.PerspectiveSwitcherBar
import com.example.localworkconnect.ui.StaggeredAnimatedEntry
import com.example.localworkconnect.ui.bounceClick
import com.example.localworkconnect.ui.theme.BlueSecondary
import com.example.localworkconnect.ui.theme.EmeraldGradientEnd
import com.example.localworkconnect.ui.theme.EmeraldGradientStart
import com.example.localworkconnect.ui.theme.LocalWorkConnectTheme
import com.example.localworkconnect.ui.theme.Slate100
import com.example.localworkconnect.ui.theme.Slate800
import com.example.localworkconnect.ui.theme.TealPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LocalWorkConnectTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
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
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 3.dp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Loading Local Work Connect...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }
        }
        return
    }

    val workerDao = remember(database) { database.workerDao() }
    val jobDao = remember(database) { database.jobDao() }

    var screen by remember { mutableStateOf("home") }
    var currentPerspective by remember { mutableStateOf(AppPerspective.WORKER) }

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            (slideInHorizontally(animationSpec = tween(300)) { width -> width / 4 } + fadeIn(animationSpec = tween(300)))
                .togetherWith(slideOutHorizontally(animationSpec = tween(250)) { width -> -width / 4 } + fadeOut(animationSpec = tween(250)))
        },
        label = "screen_transition"
    ) { targetScreen ->
        when (targetScreen) {
            "home" -> HomeScreen(
                currentPerspective = currentPerspective,
                onPerspectiveChanged = { newPerspective ->
                    currentPerspective = newPerspective
                    screen = if (newPerspective == AppPerspective.WORKER) "worker_dashboard" else "employer_dashboard"
                },
                onNavigateToWorker = {
                    currentPerspective = AppPerspective.WORKER
                    screen = "worker_dashboard"
                },
                onNavigateToEmployer = {
                    currentPerspective = AppPerspective.EMPLOYER
                    screen = "employer_dashboard"
                }
            )
            "worker_dashboard" -> WorkerDashboardScreen(
                currentPerspective = currentPerspective,
                onPerspectiveChanged = { newPerspective ->
                    currentPerspective = newPerspective
                    if (newPerspective == AppPerspective.EMPLOYER) {
                        screen = "employer_dashboard"
                    }
                },
                onNavigateToFindJobs = { screen = "find_jobs" },
                onNavigateToRegister = { screen = "register_worker" },
                onBack = { screen = "home" }
            )
            "employer_dashboard" -> EmployerDashboardScreen(
                currentPerspective = currentPerspective,
                onPerspectiveChanged = { newPerspective ->
                    currentPerspective = newPerspective
                    if (newPerspective == AppPerspective.WORKER) {
                        screen = "worker_dashboard"
                    }
                },
                onNavigateToPostJob = { screen = "post_job" },
                onNavigateToWorkerSearch = { screen = "search_workers" },
                onBack = { screen = "home" }
            )
            "find_jobs" -> FindJobsScreen(
                jobDao = jobDao,
                onBack = { screen = "worker_dashboard" }
            )
            "register_worker" -> WorkerScreen(
                workerDao = workerDao,
                onBack = { screen = "worker_dashboard" }
            )
            "post_job" -> PostJobScreen(
                jobDao = jobDao,
                onBack = { screen = "employer_dashboard" }
            )
            "search_workers" -> EmployerScreen(
                workerDao = workerDao,
                onBack = { screen = "employer_dashboard" }
            )
        }
    }
}

@Composable
fun HomeScreen(
    currentPerspective: AppPerspective,
    onPerspectiveChanged: (AppPerspective) -> Unit,
    onNavigateToWorker: () -> Unit,
    onNavigateToEmployer: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Header with Gradient Background
        StaggeredAnimatedEntry(index = 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                EmeraldGradientStart,
                                EmeraldGradientEnd
                            )
                        )
                    )
                    .padding(horizontal = 24.dp, vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.size(76.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = "🤝", fontSize = 42.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "LOCAL WORK CONNECT",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 1.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Connecting local skilled workers & employers\nwith integrated Voice Assistance",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Viewer Perspective Switcher Pill
        StaggeredAnimatedEntry(index = 1) {
            PerspectiveSwitcherBar(
                currentPerspective = currentPerspective,
                onPerspectiveChanged = onPerspectiveChanged,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Voice Assistant Feature Card
        StaggeredAnimatedEntry(index = 2) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = "Voice Assistant Ready",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Search workers or register profiles easily using voice commands in your local language.",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Role Action Cards with Staggered Entrance
        StaggeredAnimatedEntry(index = 3) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Worker Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .bounceClick(onClick = onNavigateToWorker)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = BlueSecondary.copy(alpha = 0.15f),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = "👷", fontSize = 28.sp)
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "I Am a Worker",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Find daily wage jobs, apply instantly & build your skill profile.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                        }
                    }
                }

                // Employer Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .bounceClick(onClick = onNavigateToEmployer)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = TealPrimary.copy(alpha = 0.15f),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = "🏢", fontSize = 28.sp)
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "I Am an Employer",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Post jobs, browse available skilled workers & contact candidates.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                        }
                    }
                }
            }
        }
    }
}
