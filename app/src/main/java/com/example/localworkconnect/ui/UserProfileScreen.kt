package com.example.localworkconnect.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.SwapHoriz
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
import com.example.localworkconnect.data.UserProfile
import com.example.localworkconnect.model.AppLanguage
import com.example.localworkconnect.model.KaamSetuStrings
import com.example.localworkconnect.ui.theme.BorderLight
import com.example.localworkconnect.ui.theme.CreamBackground
import com.example.localworkconnect.ui.theme.CreamSurface
import com.example.localworkconnect.ui.theme.FoliageGreen
import com.example.localworkconnect.ui.theme.ForestGreen
import com.example.localworkconnect.ui.theme.HarvestGold
import com.example.localworkconnect.ui.theme.SageSurface
import com.example.localworkconnect.ui.theme.SageSurfaceLight
import com.example.localworkconnect.ui.theme.Terracotta
import com.example.localworkconnect.ui.theme.TextForest
import com.example.localworkconnect.ui.theme.TextMuted

@Composable
fun UserProfileScreen(
    userProfile: UserProfile,
    strings: KaamSetuStrings,
    currentLanguage: AppLanguage,
    onUpdatePhone: (String) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onToggleRole: () -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var isEditingPhone by remember { mutableStateOf(false) }
    var editedPhone by remember { mutableStateOf(userProfile.phone) }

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

    val voicePhoneLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                val digitsOnly = spoken.filter { it.isDigit() }
                if (digitsOnly.isNotEmpty()) {
                    editedPhone = digitsOnly.takeLast(10)
                    speak("New number set to $editedPhone")
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Screen Header with back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextForest
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = strings.profileTitle,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextForest
            )
            Spacer(modifier = Modifier.weight(1f))
            // TTS Readout button
            IconButton(
                onClick = {
                    val roleLabel = if (userProfile.role == KaamSetuRole.WORKER) strings.workerMode else strings.employerMode
                    speak("${strings.profileTitle}: ${userProfile.name}, $roleLabel, ${strings.registeredPhone}: ${userProfile.phone}")
                }
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Read Profile",
                    tint = ForestGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 1. Profile Overview Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar with Initials
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(ForestGreen)
                        .border(2.dp, HarvestGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    val initial = userProfile.name.take(1).uppercase()
                    Text(
                        text = if (initial.isNotBlank()) initial else "K",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = HarvestGold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = userProfile.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextForest
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Role Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SageSurface,
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Text(
                        text = if (userProfile.role == KaamSetuRole.WORKER) "👷 ${strings.workerMode}" else "💼 ${strings.employerMode}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 2. Change Phone Number Card (Core User Request)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderLight),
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
                            color = SageSurfaceLight,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Phone, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = strings.registeredPhone,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextForest
                        )
                    }

                    if (!isEditingPhone) {
                        Surface(
                            onClick = {
                                editedPhone = userProfile.phone
                                isEditingPhone = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = SageSurface,
                            border = BorderStroke(1.dp, BorderLight)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = strings.changePhoneBtn,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (!isEditingPhone) {
                    // Display Current Phone
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CreamSurface,
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "+91 ${userProfile.phone}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextForest,
                                letterSpacing = 1.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Check, contentDescription = "Verified", tint = FoliageGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Active", fontSize = 12.sp, color = FoliageGreen, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                } else {
                    // In-Place Phone Edit Form with Voice STT
                    Column {
                        OutlinedTextField(
                            value = editedPhone,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() } && input.length <= 10) {
                                    editedPhone = input
                                }
                            },
                            placeholder = { Text("10-digit number") },
                            leadingIcon = { Text("+91", fontWeight = FontWeight.Bold, color = TextForest) },
                            trailingIcon = {
                                IconButton(onClick = {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, currentLanguage.speechLocaleCode)
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak 10-digit mobile number")
                                    }
                                    try {
                                        voicePhoneLauncher.launch(intent)
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "Voice input unavailable", Toast.LENGTH_SHORT).show()
                                    }
                                }) {
                                    Icon(Icons.Default.Mic, contentDescription = "Speak phone", tint = ForestGreen)
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ForestGreen,
                                unfocusedBorderColor = BorderLight,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { isEditingPhone = false },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(strings.cancelBtn, color = TextForest)
                            }

                            Button(
                                onClick = {
                                    val clean = editedPhone.trim()
                                    if (clean.length != 10) {
                                        Toast.makeText(context, "Please enter 10 digits", Toast.LENGTH_SHORT).show()
                                        speak("Please enter 10 digits")
                                        return@Button
                                    }
                                    onUpdatePhone(clean)
                                    isEditingPhone = false
                                    speak(strings.phoneUpdatedSuccess)
                                    Toast.makeText(context, strings.phoneUpdatedSuccess, Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ForestGreen,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.weight(1.3f)
                            ) {
                                Text(strings.savePhoneBtn, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. Multi-Language Selection Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = SageSurfaceLight,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Language, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = strings.appLanguage,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextForest
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val isSelected = lang == currentLanguage
                        Surface(
                            onClick = {
                                onLanguageChange(lang)
                                speak("Language changed to ${lang.displayName}")
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) ForestGreen else CreamSurface,
                            border = BorderStroke(1.dp, if (isSelected) ForestGreen else BorderLight),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = lang.nativeName,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else TextForest,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 4. Perspective Mode Switcher Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderLight),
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
                            color = SageSurfaceLight,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = strings.activeRole,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextForest
                            )
                            Text(
                                text = if (userProfile.role == KaamSetuRole.WORKER) strings.workerMode else strings.employerMode,
                                fontSize = 13.sp,
                                color = TextMuted
                            )
                        }
                    }

                    Button(
                        onClick = onToggleRole,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FoliageGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Switch", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 5. Switch Account / Re-login Button
        OutlinedButton(
            onClick = onLogout,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Terracotta),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = strings.logoutBtn,
                color = Terracotta,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
