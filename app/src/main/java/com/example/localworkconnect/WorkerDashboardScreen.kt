package com.example.localworkconnect

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.runtime.mutableStateListOf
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
import com.example.localworkconnect.ui.JobDetailsDialog
import com.example.localworkconnect.ui.JobUiUtils
import com.example.localworkconnect.ui.StaggeredAnimatedEntry
import com.example.localworkconnect.ui.VoiceAssistanceBanner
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
import com.example.localworkconnect.model.AppLanguage
import com.example.localworkconnect.model.KaamSetuStrings
import com.example.localworkconnect.ui.theme.TerracottaLight
import com.example.localworkconnect.ui.theme.TextForest
import com.example.localworkconnect.ui.theme.TextMuted
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun WorkerDashboardScreen(
    jobDao: JobDao,
    strings: KaamSetuStrings,
    currentLanguage: AppLanguage,
    userName: String = "Worker",
    userPhone: String = "",
    onNavigateToFindJobs: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var jobsList by remember { mutableStateOf<List<Job>>(emptyList()) }
    val acceptedJobIds = remember { mutableStateListOf<Int>() }
    var selectedJobForDetails by remember { mutableStateOf<Job?>(null) }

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
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "WorkerDashTTS")
        } catch (_: Exception) {}
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull() ?: ""
            if (spokenText.isNotBlank()) {
                speak("Searching jobs matching $spokenText")
                onNavigateToFindJobs()
            }
        }
    }

    fun launchVoiceSearch() {
        speak("Say the job skill or village name you are looking for")
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, currentLanguage.speechLocaleCode)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Say Skill (e.g., Plumbing, Painting, Masonry)")
            }
            voiceLauncher.launch(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Voice input not supported", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            val dbJobs = jobDao.getAllJobs()
            if (dbJobs.isEmpty()) {
                // Pre-populate realistic sample jobs matching Figma template if empty
                jobDao.insertJob(
                    Job(
                        title = "Need skilled plumber for farm pipeline",
                        description = "PVC pipeline leak fix and motor valve assembly.",
                        categorySkill = "Plumbing",
                        wage = "₹650/day",
                        location = "Mangalpur (2.5 km)",
                        employerName = "Ramesh Patel",
                        employerMobile = "9876543210"
                    )
                )
                jobDao.insertJob(
                    Job(
                        title = "Carpentry for wooden window frames",
                        description = "3 teak wood frames fitting and polishing.",
                        categorySkill = "Carpentry",
                        wage = "₹800/day",
                        location = "Ramgarh (4 km)",
                        employerName = "Suresh Verma",
                        employerMobile = "9812345678"
                    )
                )
                jobDao.insertJob(
                    Job(
                        title = "Harvest helpers needed for wheat farm",
                        description = "Urgent requirement for 3 workers for harvesting.",
                        categorySkill = "Agriculture",
                        wage = "₹550/day",
                        location = "Kisan Mandi (1.8 km)",
                        employerName = "Harpreet Singh",
                        employerMobile = "9765432109"
                    )
                )
                jobsList = jobDao.getAllJobs()
            } else {
                jobsList = dbJobs
            }
        }
    }

    selectedJobForDetails?.let { job ->
        JobDetailsDialog(
            job = job,
            strings = strings,
            onDismiss = { selectedJobForDetails = null },
            onCall = { phone ->
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                try { context.startActivity(intent) } catch (_: Exception) {}
            },
            onSpeak = { text -> speak(text) }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))

            // Hero Section (Refined, proportional typography)
            StaggeredAnimatedEntry(index = 0) {
                Column {
                    Text(
                        text = "${strings.greetingMorning}, $userName",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FoliageGreen
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = strings.findWorkNearYou,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextForest,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${jobsList.size} ${strings.opportunitiesAround}",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            }
        }

        // Search Bar with Filter Button
        item {
            StaggeredAnimatedEntry(index = 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clickable { onNavigateToFindJobs() }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.searchPlaceholder,
                                color = TextMuted,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                        modifier = Modifier
                            .size(52.dp)
                            .clickable { launchVoiceSearch() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Voice Search",
                                tint = ForestGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        // Voice Assistance Banner
        item {
            StaggeredAnimatedEntry(index = 2) {
                VoiceAssistanceBanner(
                    title = strings.voiceBannerTitle,
                    promptSample = strings.voiceBannerExample,
                    tapToSpeakLabel = strings.tapToSpeak,
                    onTapToSpeak = { launchVoiceSearch() }
                )
            }
        }

        // Section Heading: Best Matches
        item {
            StaggeredAnimatedEntry(index = 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.bestMatches,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                            color = FoliageGreen
                        )
                        Text(
                            text = strings.jobsForYourSkills,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextForest
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onNavigateToFindJobs() }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.seeAll,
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

        // Jobs Feed Cards
        items(jobsList) { job ->
            val isAccepted = acceptedJobIds.contains(job.id)

            StaggeredAnimatedEntry(index = 4) {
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
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = SageSurface
                                    ) {
                                        Text(
                                            text = job.categorySkill.uppercase(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.sp,
                                            color = FoliageGreen,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = TerracottaLight
                                    ) {
                                        Text(
                                            text = if (job.openings > 1) "${job.openings} OPENINGS" else "URGENT",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.8.sp,
                                            color = Terracotta,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    if (job.shift.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = SageSurfaceLight
                                        ) {
                                            Text(
                                                text = job.shift,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextForest,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = job.title,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextForest,
                                    lineHeight = 22.sp
                                )

                                Text(
                                    text = "Posted by ${job.employerName}",
                                    fontSize = 12.sp,
                                    color = TextMuted
                                )
                            }

                            // Sound button for Audio Readout
                            IconButton(
                                onClick = {
                                    speak("Job: ${job.title}. Location: ${job.location}. Daily wage: ${JobUiUtils.formatWage(job.wage)}. Shift: ${job.shift}. Employer: ${job.employerName}.")
                                },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(CreamBackground)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Listen to job details",
                                    tint = ForestGreen,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Metadata Grid
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = FoliageGreen,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = job.location,
                                            fontSize = 12.sp,
                                            color = TextForest,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Payments,
                                            contentDescription = null,
                                            tint = HarvestGoldAccent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = JobUiUtils.formatWage(job.wage),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ForestGreen
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = TextMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${job.shift} • ${job.perks.ifBlank { "Meals Provided" }}",
                                        fontSize = 11.sp,
                                        color = TextMuted
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Verified Employer Information Callout (Clean & Non-duplicated)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SageSurfaceLight,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Employer: ${job.employerName.ifBlank { "Verified Employer" }}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextForest
                                    )
                                    Text(
                                        text = "📞 Contact: ${job.employerMobile.ifBlank { "9876543210" }}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreen
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isAccepted) FoliageGreen.copy(alpha = 0.15f) else SageSurface
                                ) {
                                    Text(
                                        text = if (isAccepted) "✓ APPLIED" else "VERIFIED",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = FoliageGreen,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Action Buttons: Accept / Call & View Details
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isAccepted) {
                                Button(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL).apply {
                                            data = Uri.parse("tel:${job.employerMobile}")
                                        }
                                        try {
                                            context.startActivity(intent)
                                        } catch (_: Exception) {
                                            Toast.makeText(context, "Dialer unavailable", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = FoliageGreen,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.2f)
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(15.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(strings.callEmployer, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        acceptedJobIds.add(job.id)
                                        coroutineScope.launch {
                                            jobDao.insertApplication(
                                                JobApplication(
                                                    jobId = job.id,
                                                    jobTitle = job.title,
                                                    workerName = userName,
                                                    workerMobile = userPhone.ifBlank { "9876543210" },
                                                    workerSkill = job.categorySkill,
                                                    status = "APPLIED"
                                                )
                                            )
                                        }
                                        speak("Job accepted. Application recorded in your Activity.")
                                        Toast.makeText(context, "Job accepted! Application recorded in Activity.", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ForestGreen,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.2f)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(15.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(strings.acceptJob, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    selectedJobForDetails = job
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(strings.viewDetails, fontSize = 12.sp, color = TextForest, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Summary Card: Your Week
        item {
            StaggeredAnimatedEntry(index = 5) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SageSurfaceLight),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = strings.yourActivity,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = FoliageGreen,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = strings.activeCalls,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextForest
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${acceptedJobIds.size + 3}",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ForestGreen
                                    )
                                    Text(text = "Jobs accepted", fontSize = 12.sp, color = TextMuted)
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "₹2,450",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ForestGreen
                                    )
                                    Text(text = "Earned", fontSize = 12.sp, color = TextMuted)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Profile completion banner
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToRegister() }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = HarvestGoldAccent,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Default.Person,
                                            contentDescription = null,
                                            tint = ForestGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Profile 80% complete",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextForest
                                    )
                                    Text(
                                        text = "Add another skill to receive more calls",
                                        fontSize = 11.sp,
                                        color = TextMuted
                                    )
                                }

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = FoliageGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp)) // Padding for bottom floating nav
        }
    }
}
