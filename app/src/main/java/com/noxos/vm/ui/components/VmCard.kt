package com.noxos.vm.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.noxos.vm.data.model.VirtualMachine
import com.noxos.vm.data.model.VmStatus
import com.noxos.vm.ui.theme.*

@Composable
fun VmCard(
    vm: VirtualMachine,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRunning = vm.status == VmStatus.RUNNING
    val needsIso = vm.isoPath == null
    val borderGradient = when {
        isRunning -> Brush.linearGradient(listOf(NoxGreen.copy(alpha = 0.5f), NoxCyan.copy(alpha = 0.3f)))
        needsIso -> Brush.linearGradient(listOf(NoxOrange.copy(alpha = 0.3f), NoxYellow.copy(alpha = 0.2f)))
        else -> Brush.linearGradient(listOf(NoxBorderLight, Color.Transparent))
    }

    val shape = RoundedCornerShape(24.dp)

    val glowAlpha by rememberInfiniteTransition(label = "vmGlow").animateFloat(
        initialValue = if (isRunning) 0.08f else 0f,
        targetValue = if (isRunning) 0.18f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)),
            repeatMode = RepeatMode.Reverse
        ),
        label = "vmGlowAlpha"
    )

    Box(modifier = modifier.fillMaxWidth()) {
        if (isRunning) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .blur(24.dp)
                    .background(NoxGreen.copy(alpha = glowAlpha), shape)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(NoxCardSurface, NoxCardSurface.copy(alpha = 0.85f))
                    )
                )
                .border(1.dp, borderGradient, shape)
                .clickable(onClick = onClick)
                .padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val iconColors = when (vm.osType) {
                        com.noxos.vm.data.model.OsType.WINDOWS -> listOf(
                            Color(0xFF0078D4).copy(alpha = 0.2f),
                            Color(0xFF00BCF2).copy(alpha = 0.1f)
                        )
                        com.noxos.vm.data.model.OsType.KALI_LINUX -> listOf(
                            NoxPurple.copy(alpha = 0.2f),
                            NoxPink.copy(alpha = 0.1f)
                        )
                        com.noxos.vm.data.model.OsType.UBUNTU -> listOf(
                            NoxOrange.copy(alpha = 0.2f),
                            NoxRed.copy(alpha = 0.1f)
                        )
                    }

                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .blur(12.dp)
                                .background(
                                    Brush.linearGradient(iconColors.map { it.copy(alpha = it.alpha * 2) }),
                                    RoundedCornerShape(16.dp)
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(brush = Brush.linearGradient(iconColors)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(vm.osType.iconEmoji, fontSize = 26.sp)
                        }
                    }

                    Spacer(Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = vm.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = NoxTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = vm.osType.displayName,
                            style = MaterialTheme.typography.bodySmall,
                            color = NoxTextSecondary
                        )
                    }

                    if (needsIso) {
                        NeedsInstallPill()
                    } else {
                        StatusPill(status = vm.status)
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecChip("${vm.ramMb} MB", "RAM", NoxCyan, Modifier.weight(1f))
                    SpecChip("${vm.diskGb} GB", "Disco", NoxPurple, Modifier.weight(1f))
                    SpecChip("${vm.cpuCores} cores", "CPU", NoxPink, Modifier.weight(1f))
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Default.Delete, "Eliminar", tint = NoxTextMuted, modifier = Modifier.size(20.dp))
                    }

                    Spacer(Modifier.width(8.dp))

                    if (needsIso) {
                        // Show "Instalar OS" button
                        Surface(
                            onClick = onClick,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Transparent,
                            modifier = Modifier.background(
                                brush = Brush.horizontalGradient(listOf(NoxOrange, NoxYellow)),
                                shape = RoundedCornerShape(14.dp)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Download, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Instalar OS", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            }
                        }
                    } else if (isRunning) {
                        Surface(
                            onClick = onStop,
                            shape = RoundedCornerShape(14.dp),
                            color = NoxRed.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Stop, null, tint = NoxRed, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Detener", color = NoxRed, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            }
                        }
                    } else {
                        Surface(
                            onClick = onStart,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Transparent,
                            modifier = Modifier.background(
                                brush = Brush.horizontalGradient(listOf(NoxPurple, NoxPink)),
                                shape = RoundedCornerShape(14.dp)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Iniciar", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NeedsInstallPill() {
    val pulseAlpha by rememberInfiniteTransition(label = "needsOs").animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "needsPulse"
    )
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = NoxOrange.copy(alpha = 0.12f * pulseAlpha)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(NoxOrange)
            )
            Spacer(Modifier.width(6.dp))
            Text("Sin sistema", style = MaterialTheme.typography.labelSmall, color = NoxOrange, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun StatusPill(status: VmStatus) {
    val (color, label) = when (status) {
        VmStatus.RUNNING -> NoxGreen to "Activa"
        VmStatus.PAUSED -> NoxOrange to "Pausada"
        VmStatus.ERROR -> NoxRed to "Error"
        VmStatus.DOWNLOADING -> NoxCyan to "Descargando"
        VmStatus.CREATING -> NoxCyan to "Creando"
        VmStatus.STOPPED -> NoxTextMuted to "Apagada"
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (status == VmStatus.RUNNING) {
                PulsingDot(color = color)
            } else {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun PulsingDot(color: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "dotPulse"
    )
    val dotScale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1.3f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "dotScale"
    )
    Box(
        modifier = Modifier
            .size(7.dp)
            .scale(dotScale)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha))
    )
}

@Composable
private fun SpecChip(value: String, label: String, accentColor: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = accentColor.copy(alpha = 0.06f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.labelLarge, color = NoxTextPrimary, fontWeight = FontWeight.Bold)
            Text(label, fontSize = 10.sp, color = accentColor.copy(alpha = 0.7f))
        }
    }
}
