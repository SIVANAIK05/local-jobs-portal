package com.example.localworkconnect

import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localworkconnect.ui.JobUiUtils
import com.example.localworkconnect.ui.StaggeredAnimatedEntry
import com.example.localworkconnect.ui.theme.BorderLight
import com.example.localworkconnect.ui.theme.BorderSubtle
import com.example.localworkconnect.ui.theme.CreamBackground
import com.example.localworkconnect.ui.theme.CreamSurface
import com.example.localworkconnect.ui.theme.FoliageGreen
import com.example.localworkconnect.ui.theme.ForestGreen
import com.example.localworkconnect.ui.theme.HarvestGold
import com.example.localworkconnect.ui.theme.HarvestGoldAccent
import com.example.localworkconnect.ui.theme.SageSurface
import com.example.localworkconnect.ui.theme.SageSurfaceLight
import com.example.localworkconnect.ui.theme.Terracotta
import com.example.localworkconnect.ui.theme.TerracottaLight
import com.example.localworkconnect.ui.theme.TextForest
import com.example.localworkconnect.model.AppLanguage
import com.example.localworkconnect.model.KaamSetuStrings
import com.example.localworkconnect.ui.theme.TextMuted
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun EmployerDashboardScreen(
    jobDao: JobDao,
    workerDao: WorkerDao,
    strings: KaamSetuStrings,
    currentLanguage: AppLanguage,
    userName: String = "Employer",
    onNavigateToPostJob: () -> Unit,
    onNavigateToWorkerSearch: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var jobsList by remember { mutableStateOf<List<Job>>(emptyList()) }
    var workersList by remember { mutableStateOf<List<Worker>>(emptyList()) }
    var applicationsCount by remember { mutableStateOf(0) }

    // TTS Engine
    var tts: TextToSpeech? by remember { mutableStateOf(null) }
    DisposableEffect(currentLanguage) {
        var ttsEngine: TextToSpeech? = null
        try {
            ttsEngine = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsEngine?.language = currentLanguage.ttsLocale
                }
            }
        } catch (_: Exception) {}
        tts = ttsEngine
        onDispose {
            try {
                ttsEngine?.stop()
                ttsEngine?.shutdown()
            } catch (_: Exception) {}
        }
    }

    fun speak(text: String) {
        try {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "EmployerDashTTS")
        } catch (_: Exception) {}
    }

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            jobsList = jobDao.getAllJobs()
            applicationsCount = jobDao.getAllApplications().size
            val dbWorkers = workerDao.getAllWorkers()
            if (dbWorkers.isEmpty()) {
                // Populate realistic sample workers from Figma
                workerDao.insertWorker(
                    Worker(
                        name = "Raju Carpenter",
                        mobile = "9876543210",
                        skill = "Carpentry",
                        experience = "6 years",
                        location = "Mangalpur",
                        wage = "750"
                    )
                )
                workerDao.insertWorker(
                    Worker(
                        name = "Mohan Plumber",
                        mobile = "9811223344",
                        skill = "Plumbing",
                        experience = "4 years",
                        location = "Ramgarh",
                        wage = "600"
                    )
                )
                workerDao.insertWorker(
                    Worker(
                        name = "Shyam Electrician",
                        mobile = "9755443322",
                        skill = "Electrical",
                        experience = "5 years",
                        location = "Kisan Mandi",
                        wage = "700"
                    )
                )
                workersList = workerDao.getAllWorkers()
            } else {
                workersList = dbWorkers
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))

            // Hero Section matching Figma
            StaggeredAnimatedEntry(index = 0) {
                Column {
                    Text(
                        text = "${strings.greetingMorning}, $userName",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FoliageGreen
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = strings.employerGreeting,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextForest,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.employerSubtitle,
                        fontSize = 13.sp,
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Primary Action Button: Post a new job
                    Button(
                        onClick = onNavigateToPostJob,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestGreen,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.postNewJob,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Overview Metric Cards matching Figma (Active jobs, Responses, Workers nearby)
        item {
            StaggeredAnimatedEntry(index = 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Active Jobs Metric
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = SageSurface,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Assignment,
                                        contentDescription = null,
                                        tint = ForestGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${jobsList.size}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextForest
                            )
                            Text(
                                text = strings.activeJobs,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextMuted
                            )
                        }
                    }

                    // Responses Metric
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = SageSurface,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Group,
                                        contentDescription = null,
                                        tint = FoliageGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "$applicationsCount",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextForest
                            )
                            Text(
                                text = strings.responses,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextMuted
                            )
                        }
                    }

                    // Workers Nearby Metric
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = SageSurface,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Groups,
                                        contentDescription = null,
                                        tint = HarvestGoldAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${workersList.size}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextForest
                            )
                            Text(
                                text = strings.workersNearby,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }

        // Section Heading: Available Workers Directory
        item {
            StaggeredAnimatedEntry(index = 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TALENT DIRECTORY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                            color = FoliageGreen
                        )
                        Text(
                            text = strings.verifiedWorkers,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextForest
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onNavigateToWorkerSearch() }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.searchAll,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = ForestGreen,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Verified Worker Cards matching Figma
        items(workersList) { worker ->
            StaggeredAnimatedEntry(index = 3) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = SageSurface,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Default.Person,
                                            contentDescription = null,
                                            tint = ForestGreen,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = worker.name,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextForest
                                    )
                                    Text(
                                        text = "📍 ${worker.location} • ${worker.experience}",
                                        fontSize = 12.sp,
                                        color = TextMuted
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SageSurface
                            ) {
                                Text(
                                    text = worker.skill.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FoliageGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Expected: ${JobUiUtils.formatWage(worker.wage)}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen
                                )
                                Text(
                                    text = "📞 Phone: ${worker.mobile}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextForest
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(
                                    onClick = {
                                        speak("Worker: ${worker.name}. Trade: ${worker.skill}. Location: ${worker.location}. Daily wage: ${worker.wage} rupees. Mobile: ${worker.mobile}")
                                    },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(CreamBackground)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Listen",
                                        tint = ForestGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Button(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL).apply {
                                            data = Uri.parse("tel:${worker.mobile}")
                                        }
                                        try {
                                            context.startActivity(intent)
                                        } catch (_: Exception) {
                                            Toast.makeText(context, "Dialer unavailable", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ForestGreen,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(15.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.callWorker, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp)) // Floating nav spacing
        }
    }
}
