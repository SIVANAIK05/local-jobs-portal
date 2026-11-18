package com.example.localworkconnect.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localworkconnect.model.KaamSetuStrings
import com.example.localworkconnect.ui.theme.BorderLight
import com.example.localworkconnect.ui.theme.CreamBackground
import com.example.localworkconnect.ui.theme.FoliageGreen
import com.example.localworkconnect.ui.theme.ForestGreen
import com.example.localworkconnect.ui.theme.HarvestGold
import com.example.localworkconnect.ui.theme.SageSurface
import com.example.localworkconnect.ui.theme.TextForest
import com.example.localworkconnect.ui.theme.TextMuted
import kotlinx.coroutines.delay

@Composable
fun KaamSetuSplashScreen(
    strings: KaamSetuStrings,
    onAnimationFinished: () -> Unit
) {
    val scale = remember { Animatable(0.5f) }
    val alpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }

    // Pulsing outer glow animation
    val infiniteTransition = rememberInfiniteTransition(label = "splash_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    LaunchedEffect(Unit) {
        // Animate emblem in
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(650, easing = FastOutSlowInEasing)
        )
        // Fade in title and tagline
        textAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(500)
        )
        // Keep visible for branding experience then proceed
        delay(850)
        onAnimationFinished()
    }

    LaunchedEffect(Unit) {
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(400)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        CreamBackground,
                        SageSurface.copy(alpha = 0.5f),
                        CreamBackground
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Animated Logo Container with Pulsing Ring
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .scale(scale.value)
                    .alpha(alpha.value)
            ) {
                // Pulsing outer aura ring
                Box(
                    modifier = Modifier
                        .size(126.dp)
                        .scale(pulseScale)
                        .background(
                            color = HarvestGold.copy(alpha = 0.20f),
                            shape = CircleShape
                        )
                )

                // Secondary soft ring
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .border(1.5.dp, HarvestGold.copy(alpha = 0.45f), RoundedCornerShape(32.dp))
                )

                // Main Logo Badge
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = ForestGreen,
                    shadowElevation = 8.dp,
                    modifier = Modifier.size(96.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "KS",
                            color = HarvestGold,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // App Brand Name
            Text(
                text = strings.appName,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = TextForest,
                letterSpacing = 0.5.sp,
                modifier = Modifier.alpha(textAlpha.value)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Brand Tagline
            Text(
                text = strings.appTagline,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp,
                color = TextMuted,
                modifier = Modifier.alpha(textAlpha.value)
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Discreet glowing loader
            CircularProgressIndicator(
                modifier = Modifier
                    .size(24.dp)
                    .alpha(textAlpha.value),
                color = FoliageGreen,
                strokeWidth = 2.5.dp
            )
        }
    }
}
