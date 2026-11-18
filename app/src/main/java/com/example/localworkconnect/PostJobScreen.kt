package com.example.localworkconnect

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.localworkconnect.ui.StaggeredAnimatedEntry
import com.example.localworkconnect.ui.theme.BorderLight
import com.example.localworkconnect.ui.theme.CreamBackground
import com.example.localworkconnect.ui.theme.FoliageGreen
import com.example.localworkconnect.ui.theme.ForestGreen
import com.example.localworkconnect.ui.theme.SageSurface
import com.example.localworkconnect.ui.theme.TextForest
import com.example.localworkconnect.ui.theme.TextMuted
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostJobScreen(
    jobDao: JobDao,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var categorySkill by remember { mutableStateOf("") }
    var wage by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var employerName by remember { mutableStateOf("") }
    var employerMobile by remember { mutableStateOf("") }

    var currentTargetField by remember { mutableStateOf("") }

    // TTS Engine
    var tts: TextToSpeech? by remember { mutableStateOf(null) }
    DisposableEffect(context) {
        var ttsEngine: TextToSpeech? = null
        try {
            ttsEngine = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsEngine?.language = Locale.getDefault()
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
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "PostJobTTS")
    }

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
                "wage" -> wage = spokenText
                "location" -> location = spokenText
                "employerName" -> employerName = spokenText
                "employerMobile" -> employerMobile = spokenText.replace("\\s".toRegex(), "")
            }
            speak("Got it: $spokenText")
        }
    }

    fun listenVoice(field: String, prompt: String) {
        currentTargetField = field
        speak(prompt)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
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
                        "📢 Post a New Job",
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
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Voice Guidance Card matching KaamSetu
            StaggeredAnimatedEntry(index = 0) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SageSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ForestGreen,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = "Tap mic icon on any field to speak details!",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = ForestGreen,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(onClick = {
                            speak("Fill in the job title, required skill, wage, location and your mobile number to post a job.")
                        }) {
                            Icon(
                                Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Listen Guidance",
                                tint = ForestGreen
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
                    label = { Text("Job Title (e.g. Masonry, Painting)", color = TextMuted) },
                    shape = RoundedCornerShape(14.dp),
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
                    label = { Text("Required Skill (e.g. Painter, Carpenter)", color = TextMuted) },
                    shape = RoundedCornerShape(14.dp),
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
                    label = { Text("Daily Wage (e.g. ₹600/day)", color = TextMuted) },
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { listenVoice("wage", "Speak daily wage amount") }) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Wage", tint = ForestGreen)
                        }
                    }
                )
            }

            // Location
            StaggeredAnimatedEntry(index = 4) {
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Job Location / Village / City", color = TextMuted) },
                    shape = RoundedCornerShape(14.dp),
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
                    label = { Text("Job Description / Work details", color = TextMuted) },
                    shape = RoundedCornerShape(14.dp),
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
                    label = { Text("Your Name (Employer)", color = TextMuted) },
                    shape = RoundedCornerShape(14.dp),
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
                    label = { Text("Mobile Number", color = TextMuted) },
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { listenVoice("employerMobile", "Speak mobile number") }) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Mobile", tint = ForestGreen)
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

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
                        } else {
                            coroutineScope.launch {
                                val newJob = Job(
                                    title = title,
                                    description = description,
                                    categorySkill = categorySkill,
                                    wage = wage,
                                    location = location,
                                    employerName = employerName,
                                    employerMobile = employerMobile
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
                        text = "📢 Post Job Now",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
