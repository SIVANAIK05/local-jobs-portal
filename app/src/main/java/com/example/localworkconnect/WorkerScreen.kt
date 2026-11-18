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
fun WorkerScreen(
    workerDao: WorkerDao,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var skill by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var wage by remember { mutableStateOf("") }

    var message by remember { mutableStateOf("") }

    var currentVoiceField by remember { mutableStateOf("") }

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
        try {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "WorkerScreenTTS")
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
                when (currentVoiceField) {
                    "name" -> name = spokenText
                    "mobile" -> mobile = spokenText.filter { it.isDigit() }.take(10)
                    "skill" -> skill = spokenText
                    "experience" -> experience = spokenText
                    "location" -> location = spokenText
                    "wage" -> wage = spokenText.filter { it.isDigit() }
                }
                speak("Got it: $spokenText")
            }
        }
    }

    fun launchVoiceInput(field: String) {
        currentVoiceField = field
        val prompt = when (field) {
            "name" -> "Speak your full name"
            "mobile" -> "Speak your 10 digit mobile number"
            "skill" -> "Speak your skill or trade"
            "experience" -> "Speak your experience"
            "location" -> "Speak your village or city location"
            "wage" -> "Speak your expected daily wage"
            else -> "Speak now"
        }
        speak(prompt)
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
            }
            voiceLauncher.launch(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Voice input not supported on this device", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "📝 Worker Profile",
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
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Voice Guidance Card
            StaggeredAnimatedEntry(index = 0) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SageSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ForestGreen,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Mic,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = "Tap mic icon on any field to dictate!",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = ForestGreen,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(onClick = {
                            speak("Welcome to worker profile. You can tap the mic icons next to any field to dictate your information by voice.")
                        }) {
                            Icon(
                                Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Listen Instructions",
                                tint = ForestGreen
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Full Name Field
            StaggeredAnimatedEntry(index = 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name", color = TextMuted) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { launchVoiceInput("name") }) {
                        Icon(Icons.Default.Mic, contentDescription = "Voice Input Name", tint = ForestGreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mobile Number Field
            StaggeredAnimatedEntry(index = 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = mobile,
                        onValueChange = {
                            if (it.length <= 10 && it.all { c -> c.isDigit() }) {
                                mobile = it
                            }
                        },
                        label = { Text("Mobile Number (10 digits)", color = TextMuted) },
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { launchVoiceInput("mobile") }) {
                        Icon(Icons.Default.Mic, contentDescription = "Voice Input Mobile", tint = ForestGreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Skill Field
            StaggeredAnimatedEntry(index = 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = skill,
                        onValueChange = { skill = it },
                        label = { Text("Skill (e.g. Carpenter, Electrician, Plumber)", color = TextMuted) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { launchVoiceInput("skill") }) {
                        Icon(Icons.Default.Mic, contentDescription = "Voice Input Skill", tint = ForestGreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Experience Field
            StaggeredAnimatedEntry(index = 4) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = experience,
                        onValueChange = { experience = it },
                        label = { Text("Experience (e.g. 3 years)", color = TextMuted) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { launchVoiceInput("experience") }) {
                        Icon(Icons.Default.Mic, contentDescription = "Voice Input Experience", tint = ForestGreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Village / Town Field
            StaggeredAnimatedEntry(index = 5) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Village / Town Location", color = TextMuted) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { launchVoiceInput("location") }) {
                        Icon(Icons.Default.Mic, contentDescription = "Voice Input Location", tint = ForestGreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Expected Daily Wage Field
            StaggeredAnimatedEntry(index = 6) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = wage,
                        onValueChange = { wage = it },
                        label = { Text("Expected Daily Wage (₹)", color = TextMuted) },
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { launchVoiceInput("wage") }) {
                        Icon(Icons.Default.Mic, contentDescription = "Voice Input Wage", tint = ForestGreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Save Profile Button
            StaggeredAnimatedEntry(index = 7) {
                Button(
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreen,
                        contentColor = Color.White
                    ),
                    onClick = {
                        if (name.isBlank() || mobile.length != 10 || skill.isBlank() || location.isBlank()) {
                            message = "Please fill all required fields correctly (10-digit mobile number)."
                            speak(message)
                        } else {
                            coroutineScope.launch {
                                val newWorker = Worker(
                                    name = name.trim(),
                                    mobile = mobile.trim(),
                                    skill = skill.trim(),
                                    experience = experience.trim(),
                                    location = location.trim(),
                                    wage = wage.trim()
                                )
                                workerDao.insertWorker(newWorker)

                                val successText = "Worker profile for $name saved successfully!"
                                message = successText
                                speak(successText)

                                // Reset fields
                                name = ""
                                mobile = ""
                                skill = ""
                                experience = ""
                                location = ""
                                wage = ""
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = "💾 Save Worker Profile",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            if (message.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = message,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestGreen
                )
            }
        }
    }
}
