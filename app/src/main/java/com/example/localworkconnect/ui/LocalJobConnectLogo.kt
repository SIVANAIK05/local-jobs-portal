package com.example.localworkconnect.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.localworkconnect.R
import com.example.localworkconnect.ui.theme.ForestGreen
import com.example.localworkconnect.ui.theme.HarvestGold

/**
 * Official Logo for Local Job Connect.
 * Renders the custom vector emblem with optional pulsing aura.
 */
@Composable
fun LocalJobConnectLogo(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    showGlow: Boolean = false,
    cornerRadius: Dp = (size.value * 0.26f).dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "logo_glow")
    val pulseScale by if (showGlow) {
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.18f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_scale"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        if (showGlow) {
            // Pulsing golden outer glow ring
            Box(
                modifier = Modifier
                    .size(size * 1.32f)
                    .scale(pulseScale)
                    .background(
                        color = HarvestGold.copy(alpha = 0.22f),
                        shape = CircleShape
                    )
            )

            // Inner golden halo ring
            Box(
                modifier = Modifier
                    .size(size * 1.15f)
                    .border(1.5.dp, HarvestGold.copy(alpha = 0.50f), RoundedCornerShape(cornerRadius * 1.25f))
            )
        }

        Surface(
            shape = RoundedCornerShape(cornerRadius),
            color = ForestGreen,
            shadowElevation = if (showGlow) 8.dp else 2.dp,
            modifier = Modifier.size(size)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_local_job_connect_logo),
                contentDescription = "Local Job Connect Logo",
                modifier = Modifier
                    .size(size)
                    .clip(RoundedCornerShape(cornerRadius))
            )
        }
    }
}
