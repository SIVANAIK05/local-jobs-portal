package com.example.localworkconnect.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localworkconnect.ui.theme.BlueSecondary
import com.example.localworkconnect.ui.theme.Slate200
import com.example.localworkconnect.ui.theme.Slate700
import com.example.localworkconnect.ui.theme.Slate900
import com.example.localworkconnect.ui.theme.TealPrimary

enum class AppPerspective(val label: String, val iconText: String) {
    WORKER("Worker", "👷"),
    EMPLOYER("Employer", "🏢")
}

/**
 * Modern Perspective Switcher Bar providing 1-tap switching between Worker & Employer viewpoints.
 */
@Composable
fun PerspectiveSwitcherBar(
    currentPerspective: AppPerspective,
    onPerspectiveChanged: (AppPerspective) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
        tonalElevation = 3.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Visibility,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 6.dp)
                )
                Text(
                    text = "VIEWER PERSPECTIVE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Segmented Pill Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape)
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Worker Option
                val workerSelected = currentPerspective == AppPerspective.WORKER
                val workerBgColor by animateColorAsState(
                    targetValue = if (workerSelected) BlueSecondary else Color.Transparent,
                    animationSpec = tween(durationMillis = 250),
                    label = "workerBg"
                )
                val workerTextColor by animateColorAsState(
                    targetValue = if (workerSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(durationMillis = 250),
                    label = "workerText"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(workerBgColor)
                        .clickable { onPerspectiveChanged(AppPerspective.WORKER) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Engineering,
                            contentDescription = null,
                            tint = workerTextColor,
                            modifier = Modifier.height(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Worker View",
                            fontSize = 13.sp,
                            fontWeight = if (workerSelected) FontWeight.Bold else FontWeight.Medium,
                            color = workerTextColor
                        )
                    }
                }

                // Employer Option
                val employerSelected = currentPerspective == AppPerspective.EMPLOYER
                val employerBgColor by animateColorAsState(
                    targetValue = if (employerSelected) TealPrimary else Color.Transparent,
                    animationSpec = tween(durationMillis = 250),
                    label = "employerBg"
                )
                val employerTextColor by animateColorAsState(
                    targetValue = if (employerSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(durationMillis = 250),
                    label = "employerText"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(employerBgColor)
                        .clickable { onPerspectiveChanged(AppPerspective.EMPLOYER) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Business,
                            contentDescription = null,
                            tint = employerTextColor,
                            modifier = Modifier.height(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Employer View",
                            fontSize = 13.sp,
                            fontWeight = if (employerSelected) FontWeight.Bold else FontWeight.Medium,
                            color = employerTextColor
                        )
                    }
                }
            }
        }
    }
}
