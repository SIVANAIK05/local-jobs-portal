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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.example.localworkconnect.ui.JobDetailsDialog
import com.example.localworkconnect.ui.JobUiUtils
import com.example.localworkconnect.ui.StaggeredAnimatedEntry
import com.example.localworkconnect.ui.theme.BorderLight
import com.example.localworkconnect.ui.theme.BorderSubtle
import com.example.localworkconnect.ui.theme.CreamBackground
import com.example.localworkconnect.ui.theme.FoliageGreen
import com.example.localworkconnect.ui.theme.ForestGreen
import com.example.localworkconnect.ui.theme.HarvestGoldAccent
import com.example.localworkconnect.ui.theme.SageSurface
import com.example.localworkconnect.ui.theme.Terracotta
import com.example.localworkconnect.ui.theme.TerracottaLight
import com.example.localworkconnect.ui.theme.TextForest
import com.example.localworkconnect.model.AppLanguage
import com.example.localworkconnect.model.EnglishStrings
import com.example.localworkconnect.model.KaamSetuStrings
import com.example.localworkconnect.ui.theme.TextMuted
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FindJobsScreen(
    jobDao: JobDao,
    strings: KaamSetuStrings = EnglishStrings,
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    defaultWorkerName: String = "",
    defaultWorkerMobile: String = "",
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var jobsList by remember { mutableStateOf<List<Job>>(emptyList()) }

    var selectedJobForApply by remember { mutableStateOf<Job?>(null) }
    var selectedJobForDetails by remember { mutableStateOf<Job?>(null) }
    var applicantName by remember { mutableStateOf(defaultWorkerName) }
    var applicantMobile by remember { mutableStateOf(defaultWorkerMobile) }
    var applicantSkill by remember { mutableStateOf("") }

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
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "FindJobsTTS")
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull() ?: ""
            searchQuery = spokenText
            speak("Searching jobs for $spokenText")
        }
    }

    fun startVoiceSearch() {
        speak("Say the job name, skill or location you are looking for")
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, currentLanguage.speechLocaleCode)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Search Jobs")
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Voice input not supported", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(searchQuery) {
        coroutineScope.launch {
            jobsList = if (searchQuery.isBlank()) {
                jobDao.getAllJobs()
            } else {
                jobDao.searchJobs(searchQuery)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "🔍 Find Local Jobs",
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = TextForest
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextForest
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CreamBackground
                )
            )
        },
        containerColor = CreamBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Voice Search Input Box with Animated Entry
            StaggeredAnimatedEntry(index = 0) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search Job, Skill or Location", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            tint = ForestGreen
                        )
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextMuted)
                                }
                            }
                            IconButton(onClick = { startVoiceSearch() }) {
                                Icon(
                                    Icons.Default.Mic,
                                    contentDescription = "Voice Search",
                                    tint = ForestGreen
                                )
                            }
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (jobsList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = SageSurface,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = "📋", fontSize = 32.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No jobs found.",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextForest
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try another skill query or switch to Employer View to post one!",
                            fontSize = 13.sp,
                            color = TextMuted
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(jobsList) { index, job ->
                        StaggeredAnimatedEntry(index = index + 1, baseDelayMillis = 40) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp)
                                ) {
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
                                                        color = Terracotta,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }

                                                if (job.shift.isNotBlank()) {
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = SageSurface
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

                                        IconButton(
                                            onClick = {
                                                speak("Job title: ${job.title}. Location: ${job.location}. Daily wage: ${JobUiUtils.formatWage(job.wage)}. Shift: ${job.shift}. Employer name: ${job.employerName}.")
                                            },
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(CreamBackground)
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "Read Details",
                                                tint = ForestGreen,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                                            .padding(10.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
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
                                                        color = TextForest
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

                                    if (job.description.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = job.description,
                                            fontSize = 12.sp,
                                            color = TextMuted,
                                            lineHeight = 16.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Verified Employer Callout (Clean & Single Tap Dial)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = SageSurface,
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
                                                    text = "Employer: ${job.employerName.ifBlank { "Direct Employer" }}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = TextForest
                                                )
                                                Text(
                                                    text = "📞 Phone: ${job.employerMobile.ifBlank { "9876543210" }}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ForestGreen
                                                )
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = FoliageGreen.copy(alpha = 0.15f)
                                            ) {
                                                Text(
                                                    text = "VERIFIED",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = FoliageGreen,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { selectedJobForDetails = job },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("View Details", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextForest)
                                        }

                                        Button(
                                            onClick = { selectedJobForApply = job },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1.2f),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ForestGreen,
                                                contentColor = Color.White
                                            )
                                        ) {
                                            Text("Apply Now", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // View Details Dialog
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

    // Apply Modal Dialog
    selectedJobForApply?.let { job ->
        AlertDialog(
            onDismissRequest = { selectedJobForApply = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = Color.White,
            title = {
                Text(
                    text = "Apply for ${job.title}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextForest
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        color = SageSurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "💰 Wage: ${JobUiUtils.formatWage(job.wage)}  •  📍 ${job.location}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = ForestGreen,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    OutlinedTextField(
                        value = applicantName,
                        onValueChange = { applicantName = it },
                        label = { Text("Your Name") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = applicantMobile,
                        onValueChange = { applicantMobile = it },
                        label = { Text("Your Mobile Number") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = applicantSkill,
                        onValueChange = { applicantSkill = it },
                        label = { Text("Your Primary Skill") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreen,
                        contentColor = Color.White
                    ),
                    onClick = {
                        if (applicantName.isBlank() || applicantMobile.isBlank()) {
                            Toast.makeText(context, "Please enter Name & Mobile Number", Toast.LENGTH_SHORT).show()
                        } else {
                            coroutineScope.launch {
                                val application = JobApplication(
                                    jobId = job.id,
                                    jobTitle = job.title,
                                    workerName = applicantName,
                                    workerMobile = applicantMobile,
                                    workerSkill = applicantSkill
                                )
                                jobDao.insertApplication(application)
                                speak("Your job application has been submitted successfully!")
                                Toast.makeText(context, "Applied Successfully!", Toast.LENGTH_SHORT).show()
                                selectedJobForApply = null
                            }
                        }
                    }
                ) {
                    Text("Submit Application", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedJobForApply = null }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}
