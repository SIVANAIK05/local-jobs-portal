package com.example.localworkconnect

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localworkconnect.model.AppLanguage
import com.example.localworkconnect.model.KaamSetuStrings
import com.example.localworkconnect.ui.StaggeredAnimatedEntry
import com.example.localworkconnect.ui.theme.BorderLight
import com.example.localworkconnect.ui.theme.CreamBackground
import com.example.localworkconnect.ui.theme.CreamSurface
import com.example.localworkconnect.ui.theme.FoliageGreen
import com.example.localworkconnect.ui.theme.ForestGreen
import com.example.localworkconnect.ui.theme.HarvestGold
import com.example.localworkconnect.ui.theme.SageSurface
import com.example.localworkconnect.ui.theme.SageSurfaceLight
import com.example.localworkconnect.ui.theme.TextForest
import com.example.localworkconnect.ui.theme.TextMuted
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostJobScreen(
    jobDao: JobDao,
    strings: KaamSetuStrings,
    currentLanguage: AppLanguage,
    defaultEmployerName: String = "",
    defaultEmployerMobile: String = "",
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var categorySkill by remember { mutableStateOf("") }
    var wage by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var employerName by remember { mutableStateOf(defaultEmployerName) }
    var employerMobile by remember { mutableStateOf(defaultEmployerMobile) }
    var shift by remember { mutableStateOf("Full Day (8 hrs)") }
    var openings by remember { mutableStateOf(1) }
    var selectedPerks by remember { mutableStateOf(setOf("Meals Provided")) }

    var currentTargetField by remember { mutableStateOf("") }

    // TTS Engine
    var tts: TextToSpeech? by remember { mutableStateOf(null) }
    DisposableEffect(currentLanguage) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = currentLanguage.ttsLocale
            }
        }
        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "PostJobTTS")
    }

    // Individual field voice launcher
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull() ?: ""

            when (currentTargetField) {
                "title" -> title = spokenText
                "description" -> description = spokenText
                "categorySkill" -> categorySkill = spokenText
                "wage" -> wage = spokenText.filter { it.isDigit() }
                "location" -> location = spokenText
                "employerName" -> employerName = spokenText
                "employerMobile" -> employerMobile = spokenText.filter { it.isDigit() }.takeLast(10)
            }
            speak("Got it: $spokenText")
        }
    }

    // Smart Multi-field Voice Assistant for Employer
    val smartSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull() ?: ""
            if (spoken.isNotBlank()) {
                // Extract wage if numbers found
                val digits = Regex("\\d+").findAll(spoken).map { it.value }.toList()
                val wageFound = digits.firstOrNull { it.toIntOrNull() in 200..10000 }
                if (wageFound != null) {
                    wage = wageFound
                }

                // Extract skill keywords
                val skillsList = listOf(
                    "plumber" to "Plumbing", "electrician" to "Electrician", "mason" to "Masonry",
                    "carpenter" to "Carpentry", "painter" to "Painting", "welder" to "Welding",
                    "driver" to "Driver", "helper" to "Helper", "farm" to "Agriculture",
                    "ప్లంబర్" to "Plumbing", "ఎలక్ట్రీషియన్" to "Electrician", "తాపీ" to "Masonry",
                    "పెయింటర్" to "Painting", "కార్పెంటర్" to "Carpentry",
                    "प्लम्बर" to "Plumbing", "इलेक्ट्रीशियन" to "Electrician", "राजमिस्त्री" to "Masonry",
                    "पेंटर" to "Painting", "बढ़ई" to "Carpentry"
                )
                val matched = skillsList.firstOrNull { spoken.contains(it.first, ignoreCase = true) }
                if (matched != null) {
                    categorySkill = matched.second
                    if (title.isBlank()) title = spoken
                } else {
                    if (title.isBlank()) title = spoken
                }

                if (description.isBlank()) {
                    description = spoken
                }

                // Detect shift
                if (spoken.contains("half day", ignoreCase = true) || spoken.contains("morning", ignoreCase = true) || spoken.contains("आधा", ignoreCase = true)) {
                    shift = "Half Day (4 hrs)"
                }

                // Detect workers openings
                if (spoken.contains("2 worker", ignoreCase = true) || spoken.contains("two", ignoreCase = true) || spoken.contains("ఇద్దరు", ignoreCase = true) || spoken.contains("दो", ignoreCase = true)) {
                    openings = 2
                } else if (spoken.contains("3 worker", ignoreCase = true) || spoken.contains("three", ignoreCase = true) || spoken.contains("ముగ్గురు", ignoreCase = true) || spoken.contains("तीन", ignoreCase = true)) {
                    openings = 3
                }

                // Detect food / meals
                if (spoken.contains("food", ignoreCase = true) || spoken.contains("meal", ignoreCase = true) || spoken.contains("lunch", ignoreCase = true) || spoken.contains("భోజనం", ignoreCase = true) || spoken.contains("खाना", ignoreCase = true)) {
                    selectedPerks = selectedPerks + "Meals Provided"
                }

                // Detect tools
                if (spoken.contains("tool", ignoreCase = true) || spoken.contains("సామాగ్రి", ignoreCase = true) || spoken.contains("औज़ार", ignoreCase = true)) {
                    selectedPerks = selectedPerks + "Tools Provided"
                }

                speak("Processed job details from voice: $spoken")
                Toast.makeText(context, "Voice details filled!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun listenVoice(field: String, prompt: String) {
        currentTargetField = field
        speak(prompt)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, currentLanguage.speechLocaleCode)
            putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Voice input not supported", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        strings.postJobTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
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
                actions = {
                    IconButton(onClick = {
                        speak("${strings.postJobTitle}. ${strings.voiceAssistantPrompt}")
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Listen Guidance",
                            tint = ForestGreen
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
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Prominent Voice Assistant Card for Employer (Core User Requirement)
            StaggeredAnimatedEntry(index = 0) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ForestGreen),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = HarvestGold,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Default.RecordVoiceOver,
                                            contentDescription = null,
                                            tint = ForestGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = strings.voiceAssistantEmployer,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = strings.voiceAssistantPrompt,
                                        fontSize = 11.sp,
                                        color = CreamBackground.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, currentLanguage.speechLocaleCode)
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Describe the job (e.g. Electrician needed in Mangalagiri for 600 rupees)")
                                }
                                try {
                                    smartSpeechLauncher.launch(intent)
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Voice input not supported", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HarvestGold,
                                contentColor = ForestGreen
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "🎤 ${strings.tapToSpeak}",
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )
                        }
                    }
                }
            }

            // Quick Trade Presets
            Text(
                text = "⚡ Quick Skill Categories",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextForest
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val presets = listOf("Electrician", "Plumber", "Masonry", "Painting", "Carpentry", "Welder", "Farm Helper", "Driver")
                presets.forEach { skillName ->
                    val isSelected = categorySkill.equals(skillName, ignoreCase = true)
                    Surface(
                        onClick = {
                            categorySkill = skillName
                            if (title.isBlank()) title = "$skillName needed"
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) ForestGreen else Color.White,
                        border = BorderStroke(1.dp, if (isSelected) ForestGreen else BorderLight),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = skillName,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextForest
                            )
                        }
                    }
                }
            }

            // Job Title
            StaggeredAnimatedEntry(index = 1) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.jobTitleLabel, color = TextMuted) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = BorderLight
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { listenVoice("title", "Speak the job title") }) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Title", tint = ForestGreen)
                        }
                    }
                )
            }

            // Category / Required Skill
            StaggeredAnimatedEntry(index = 2) {
                OutlinedTextField(
                    value = categorySkill,
                    onValueChange = { categorySkill = it },
                    label = { Text(strings.skillCategoryLabel, color = TextMuted) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = BorderLight
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { listenVoice("categorySkill", "Speak required skill") }) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Skill", tint = ForestGreen)
                        }
                    }
                )
            }

            // Daily Wage
            StaggeredAnimatedEntry(index = 3) {
                OutlinedTextField(
                    value = wage,
                    onValueChange = { wage = it },
                    label = { Text(strings.dailyWageLabel, color = TextMuted) },
                    prefix = { Text("₹ ", fontWeight = FontWeight.Bold, color = ForestGreen) },
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = BorderLight
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { listenVoice("wage", "Speak daily wage amount") }) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Wage", tint = ForestGreen)
                        }
                    }
                )
            }

            // Work Timings / Shift Chips (Industry Standard)
            Text(
                text = "⏰ ${strings.shiftTimingsLabel}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextForest
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val shifts = listOf(
                    "Full Day (8 hrs)" to strings.fullDayShift,
                    "Half Day (4 hrs)" to strings.halfDayShift,
                    "Flexible" to strings.flexibleShift
                )
                shifts.forEach { (shiftKey, shiftLabel) ->
                    val isSelected = shift == shiftKey
                    Surface(
                        onClick = { shift = shiftKey },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) ForestGreen else Color.White,
                        border = BorderStroke(1.dp, if (isSelected) ForestGreen else BorderLight),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = shiftLabel,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextForest
                            )
                        }
                    }
                }
            }

            // Workers Needed / Openings
            Text(
                text = "👥 ${strings.openingsLabel}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextForest
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(1 to "1 Worker", 2 to "2 Workers", 3 to "3+ Workers").forEach { (count, label) ->
                    val isSelected = openings == count
                    Surface(
                        onClick = { openings = count },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) ForestGreen else Color.White,
                        border = BorderStroke(1.dp, if (isSelected) ForestGreen else BorderLight),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextForest
                            )
                        }
                    }
                }
            }

            // Perks & Facilities (Multi-toggle)
            Text(
                text = "✨ ${strings.perksFacilitiesLabel}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextForest
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val perksList = listOf(
                    "Meals Provided" to strings.mealsProvided,
                    "Tools Provided" to strings.toolsProvided,
                    "Immediate Joining" to strings.immediateJoining
                )
                perksList.forEach { (perkKey, perkLabel) ->
                    val isSelected = selectedPerks.contains(perkKey)
                    Surface(
                        onClick = {
                            selectedPerks = if (isSelected) {
                                selectedPerks - perkKey
                            } else {
                                selectedPerks + perkKey
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) SageSurface else Color.White,
                        border = BorderStroke(1.dp, if (isSelected) FoliageGreen else BorderLight),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = perkLabel,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) ForestGreen else TextForest
                            )
                        }
                    }
                }
            }

            // Location
            StaggeredAnimatedEntry(index = 4) {
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text(strings.workLocationLabel, color = TextMuted) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = BorderLight
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { listenVoice("location", "Speak job location") }) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Location", tint = ForestGreen)
                        }
                    }
                )
            }

            // Description
            StaggeredAnimatedEntry(index = 5) {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(strings.descriptionLabel, color = TextMuted) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = BorderLight
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { listenVoice("description", "Speak job description") }) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Description", tint = ForestGreen)
                        }
                    }
                )
            }

            // Employer Name
            StaggeredAnimatedEntry(index = 6) {
                OutlinedTextField(
                    value = employerName,
                    onValueChange = { employerName = it },
                    label = { Text(strings.employerNameLabel, color = TextMuted) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = BorderLight
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { listenVoice("employerName", "Speak your name") }) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Employer Name", tint = ForestGreen)
                        }
                    }
                )
            }

            // Mobile Number
            StaggeredAnimatedEntry(index = 7) {
                OutlinedTextField(
                    value = employerMobile,
                    onValueChange = { employerMobile = it },
                    label = { Text(strings.employerPhoneLabel, color = TextMuted) },
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = BorderLight
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { listenVoice("employerMobile", "Speak mobile number") }) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Mobile", tint = ForestGreen)
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Submit Button
            StaggeredAnimatedEntry(index = 8) {
                Button(
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreen,
                        contentColor = Color.White
                    ),
                    onClick = {
                        if (title.isBlank() || location.isBlank() || employerMobile.isBlank()) {
                            Toast.makeText(context, "Please fill in Title, Location, and Mobile Number", Toast.LENGTH_SHORT).show()
                            speak("Please fill in Title, Location, and Mobile Number")
                        } else {
                            coroutineScope.launch {
                                val formattedWage = com.example.localworkconnect.ui.JobUiUtils.formatWage(wage)
                                val perksString = if (selectedPerks.isEmpty()) "Immediate Joining" else selectedPerks.joinToString(" • ")
                                val newJob = Job(
                                    title = title,
                                    description = description,
                                    categorySkill = categorySkill,
                                    wage = formattedWage,
                                    location = location,
                                    employerName = employerName,
                                    employerMobile = employerMobile,
                                    shift = shift,
                                    openings = openings,
                                    perks = perksString
                                )
                                jobDao.insertJob(newJob)
                                speak("Job posted successfully!")
                                Toast.makeText(context, "Job Posted Successfully!", Toast.LENGTH_SHORT).show()
                                onBack()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = strings.submitJobBtn,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
