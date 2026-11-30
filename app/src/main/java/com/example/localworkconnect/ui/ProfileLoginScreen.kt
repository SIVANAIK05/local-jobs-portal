package com.example.localworkconnect.ui

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localworkconnect.model.AppLanguage
import com.example.localworkconnect.model.KaamSetuStrings
import com.example.localworkconnect.model.getStrings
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

@Composable
fun ProfileLoginScreen(
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onLoginComplete: (name: String, phone: String, role: KaamSetuRole, language: AppLanguage) -> Unit
) {
    val context = LocalContext.current
    val strings = remember(currentLanguage) { getStrings(currentLanguage) }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(KaamSetuRole.WORKER) }

    // TTS Setup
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
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    // Voice Input Launchers
    val voiceNameLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                name = spoken.trim()
                speak("Name set to $name")
            }
        }
    }

    val voicePhoneLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                val digitsOnly = spoken.filter { it.isDigit() }
                if (digitsOnly.isNotEmpty()) {
                    phone = digitsOnly.takeLast(10)
                    speak("Phone set to $phone")
                }
            }
        }
    }

    fun launchVoiceInput(launcher: androidx.activity.result.ActivityResultLauncher<Intent>) {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, currentLanguage.speechLocaleCode)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak clearly in ${currentLanguage.displayName}")
        }
        try {
            launcher.launch(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Voice input unavailable", Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Top Language Selector Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LocalJobConnectLogo(size = 34.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.appName, fontWeight = FontWeight.Bold, color = TextForest, fontSize = 18.sp)
                }

                // Language Chips
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        val isSelected = lang == currentLanguage
                        Surface(
                            onClick = { onLanguageChange(lang) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) ForestGreen else CreamSurface,
                            border = BorderStroke(1.dp, if (isSelected) ForestGreen else BorderLight),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lang.nativeName,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else TextForest
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Welcome Header
            Text(
                text = strings.loginWelcome,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = TextForest,
                lineHeight = 32.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.loginSubtitle,
                fontSize = 14.sp,
                color = TextMuted,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Role Preference Selection Cards
            Text(
                text = strings.chooseRole,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextForest
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Worker Card
                val isWorker = selectedRole == KaamSetuRole.WORKER
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedRole = KaamSetuRole.WORKER },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isWorker) SageSurface else Color.White
                    ),
                    border = BorderStroke(if (isWorker) 2.dp else 1.dp, if (isWorker) ForestGreen else BorderLight)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("👷", fontSize = 24.sp)
                            if (isWorker) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = strings.workerRole,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextForest,
                            lineHeight = 16.sp
                        )
                    }
                }

                // Employer Card
                val isEmployer = selectedRole == KaamSetuRole.EMPLOYER
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedRole = KaamSetuRole.EMPLOYER },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isEmployer) SageSurface else Color.White
                    ),
                    border = BorderStroke(if (isEmployer) 2.dp else 1.dp, if (isEmployer) ForestGreen else BorderLight)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("💼", fontSize = 24.sp)
                            if (isEmployer) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = strings.employerRole,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextForest,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Full Name Input with Mic
            Text(
                text = strings.enterYourName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextForest
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("e.g. Raju Kumar / Lakshmi", color = TextMuted) },
                leadingIcon = {
                    Icon(Icons.Default.Person, contentDescription = null, tint = FoliageGreen)
                },
                trailingIcon = {
                    IconButton(onClick = { launchVoiceInput(voiceNameLauncher) }) {
                        Icon(Icons.Default.Mic, contentDescription = "Speak Name", tint = ForestGreen)
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ForestGreen,
                    unfocusedBorderColor = BorderLight,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Phone Number Input with Mic
            Text(
                text = strings.enterYourPhone,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextForest
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { input ->
                    if (input.all { it.isDigit() } && input.length <= 10) {
                        phone = input
                    }
                },
                placeholder = { Text("10-digit mobile number", color = TextMuted) },
                leadingIcon = {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = FoliageGreen)
                },
                trailingIcon = {
                    IconButton(onClick = { launchVoiceInput(voicePhoneLauncher) }) {
                        Icon(Icons.Default.Mic, contentDescription = "Speak Phone", tint = ForestGreen)
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ForestGreen,
                    unfocusedBorderColor = BorderLight,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Submit Continue Button
            Button(
                onClick = {
                    val cleanName = name.trim()
                    val cleanPhone = phone.trim()
                    if (cleanName.isBlank()) {
                        Toast.makeText(context, "Please enter your name", Toast.LENGTH_SHORT).show()
                        speak("Please enter your name")
                        return@Button
                    }
                    if (cleanPhone.length != 10) {
                        Toast.makeText(context, "Please enter a valid 10-digit phone number", Toast.LENGTH_SHORT).show()
                        speak("Please enter a valid 10-digit phone number")
                        return@Button
                    }
                    speak("Welcome to Local Job Connect, $cleanName")
                    onLoginComplete(cleanName, cleanPhone, selectedRole, currentLanguage)
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreen,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = strings.continueBtn,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Low-Friction Market Option: Explore First as Guest
            OutlinedButton(
                onClick = {
                    val guestName = if (selectedRole == KaamSetuRole.WORKER) "Worker" else "Employer"
                    speak("Welcome to Local Job Connect")
                    onLoginComplete(guestName, "", selectedRole, currentLanguage)
                },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, ForestGreen.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = when (currentLanguage) {
                        AppLanguage.TELUGU -> "ముందుగా పనులను చూడండి (అతిథిగా)"
                        AppLanguage.HINDI -> "पहले काम देखें (अतिथि मोड)"
                        AppLanguage.ENGLISH -> "Explore Jobs First (Browse as Guest)"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestGreen
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
