package com.noxos.vm.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noxos.vm.data.model.OsType
import com.noxos.vm.ui.theme.*

@Composable
fun OsCard(
    osType: OsType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (gradStart, gradEnd) = when (osType) {
        OsType.WINDOWS -> Color(0xFF0078D4).copy(alpha = 0.15f) to Color(0xFF00BCF2).copy(alpha = 0.08f)
        OsType.KALI_LINUX -> NoxPurple.copy(alpha = 0.15f) to NoxPink.copy(alpha = 0.08f)
        OsType.UBUNTU -> NoxOrange.copy(alpha = 0.15f) to NoxRed.copy(alpha = 0.08f)
    }

    val accentColor = when (osType) {
        OsType.WINDOWS -> Color(0xFF00BCF2)
        OsType.KALI_LINUX -> NoxPurpleLight
        OsType.UBUNTU -> NoxOrange
    }

    val shape = RoundedCornerShape(24.dp)

    // Subtle icon pulse
    val iconPulse by rememberInfiniteTransition(label = "osPulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)),
            repeatMode = RepeatMode.Reverse
        ),
        label = "iconPulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                brush = Brush.horizontalGradient(listOf(gradStart, gradEnd))
            )
            .border(1.dp, Brush.linearGradient(listOf(NoxBorderLight, Color.Transparent)), shape)
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Icon with glow
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .blur(16.dp)
                        .background(
                            accentColor.copy(alpha = 0.15f),
                            RoundedCornerShape(18.dp)
                        )
                )
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .scale(iconPulse)
                        .clip(RoundedCornerShape(18.dp))
                        .background(NoxElevated.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(osType.iconEmoji, fontSize = 32.sp)
                }
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = osType.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = NoxTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = osType.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = NoxTextSecondary,
                    maxLines = 2,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniChip("${osType.defaultRamMb} MB", accentColor)
                    MiniChip("${osType.defaultDiskGb} GB", accentColor)
                }
            }

            Spacer(Modifier.width(8.dp))

            // Animated arrow button
            val arrowPulse by rememberInfiniteTransition(label = "arrow").animateFloat(
                initialValue = 0f,
                targetValue = 4f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "arrowMove"
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accentColor.copy(alpha = 0.15f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.ArrowForward,
                        "Instalar",
                        tint = accentColor,
                        modifier = Modifier
                            .size(22.dp)
                            .offset(x = arrowPulse.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniChip(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.1f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            fontSize = 11.sp,
            color = color.copy(alpha = 0.8f),
            fontWeight = FontWeight.Medium
        )
    }
}
