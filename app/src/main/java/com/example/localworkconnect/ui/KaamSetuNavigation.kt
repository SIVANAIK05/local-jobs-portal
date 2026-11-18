package com.example.localworkconnect.ui

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localworkconnect.ui.theme.BorderLight
import com.example.localworkconnect.ui.theme.CreamBackground
import com.example.localworkconnect.ui.theme.CreamSurface
import com.example.localworkconnect.ui.theme.FoliageGreen
import com.example.localworkconnect.ui.theme.ForestGreen
import com.example.localworkconnect.ui.theme.HarvestGold
import com.example.localworkconnect.ui.theme.SageSurface
import com.example.localworkconnect.ui.theme.Terracotta
import com.example.localworkconnect.ui.theme.TextForest
import com.example.localworkconnect.ui.theme.TextMuted

enum class KaamSetuRole(val label: String, val badgeText: String) {
    WORKER("Worker mode", "👷 Worker"),
    EMPLOYER("Employer mode", "🏢 Employer")
}

enum class KaamSetuTab(val label: String, val workerLabel: String, val employerLabel: String) {
    HOME("Home", "Home", "Home"),
    JOBS("Jobs", "Find jobs", "My jobs"),
    ACTIVITY("Activity", "Activity", "Activity"),
    PROFILE("Profile", "Profile", "Profile")
}

/**
 * Top App Header matching KaamSetu Figma design with Role Switcher at the top right.
 */
@Composable
fun KaamSetuHeader(
    currentRole: KaamSetuRole,
    onToggleRole: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        color = CreamBackground.copy(alpha = 0.95f),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: KaamSetu Brand Logo & Tagline
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ForestGreen,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "KS",
                            color = HarvestGold,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = "KaamSetu",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextForest,
                        lineHeight = 20.sp
                    )
                    Text(
                        text = "WORK • DIGNITY • GROWTH",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = TextMuted
                    )
                }
            }

            // Right: Role Switcher Icon / Button at top right + Notification bell
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Top-Right Role Change Pill Button
                Surface(
                    onClick = onToggleRole,
                    shape = RoundedCornerShape(20.dp),
                    color = SageSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.heightIn(min = 36.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Switch Role",
                            tint = ForestGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = currentRole.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen
                        )
                    }
                }

                // Notification Bell
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CreamSurface)
                        .border(1.dp, BorderLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        tint = TextForest,
                        modifier = Modifier.size(18.dp)
                    )
                    // Unread dot
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .align(Alignment.TopEnd)
                            .padding(top = 1.dp, end = 1.dp)
                            .clip(CircleShape)
                            .background(Terracotta)
                    )
                }
            }
        }
    }
}

/**
 * Floating Bottom Navigation Bar matching KaamSetu Figma design.
 */
@Composable
fun KaamSetuBottomNav(
    selectedTab: KaamSetuTab,
    onTabSelected: (KaamSetuTab) -> Unit,
    currentRole: KaamSetuRole,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .shadow(12.dp, RoundedCornerShape(28.dp), ambientColor = ForestGreen.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(28.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs = listOf(
                KaamSetuTab.HOME to Icons.Default.Home,
                KaamSetuTab.JOBS to if (currentRole == KaamSetuRole.WORKER) Icons.Default.Search else Icons.Default.Work,
                KaamSetuTab.ACTIVITY to Icons.AutoMirrored.Filled.Assignment,
                KaamSetuTab.PROFILE to Icons.Default.Person
            )

            tabs.forEach { (tab, icon) ->
                val isSelected = selectedTab == tab
                val label = when (tab) {
                    KaamSetuTab.HOME -> tab.label
                    KaamSetuTab.JOBS -> if (currentRole == KaamSetuRole.WORKER) tab.workerLabel else tab.employerLabel
                    KaamSetuTab.ACTIVITY -> tab.label
                    KaamSetuTab.PROFILE -> tab.label
                }

                val iconColor by animateColorAsState(
                    targetValue = if (isSelected) ForestGreen else TextMuted,
                    animationSpec = tween(200),
                    label = "iconColor"
                )

                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) SageSurface else Color.Transparent,
                    animationSpec = tween(200),
                    label = "tabBg"
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(bgColor)
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = iconColor,
                            modifier = Modifier.size(20.dp)
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )
                        }
                    }
                }
            }
        }
    }
}
