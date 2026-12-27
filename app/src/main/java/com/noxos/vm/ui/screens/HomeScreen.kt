package com.noxos.vm.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noxos.vm.data.model.VirtualMachine
import com.noxos.vm.ui.components.VmCard
import com.noxos.vm.ui.theme.*
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.sin

@Composable
fun HomeScreen(
    machinesFlow: StateFlow<List<VirtualMachine>>,
    onNewVm: () -> Unit,
    onVmClick: (VirtualMachine) -> Unit,
    onStartVm: (VirtualMachine) -> Unit,
    onStopVm: (VirtualMachine) -> Unit,
    onDeleteVm: (VirtualMachine) -> Unit,
    onSettings: () -> Unit
) {
    val machines by machinesFlow.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(NoxBlack)) {
        // Animated gradient orbs background
        AnimatedBackground()

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Spacer(Modifier.height(40.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "NoxOS",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(
                                brush = Brush.horizontalGradient(
                                    listOf(NoxPurple, NoxCyan)
                                )
                            )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tu PC virtual de bolsillo",
                            style = MaterialTheme.typography.bodyLarge,
                            color = NoxTextSecondary
                        )
                    }
                    Surface(
                        onClick = onSettings,
                        shape = CircleShape,
                        color = NoxGlass,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "Ajustes",
                                tint = NoxTextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Quick stats bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickStat(
                        label = "VMs activas",
                        value = "${machines.count { it.status == com.noxos.vm.data.model.VmStatus.RUNNING }}",
                        color = NoxGreen,
                        modifier = Modifier.weight(1f)
                    )
                    QuickStat(
                        label = "Total VMs",
                        value = "${machines.size}",
                        color = NoxPurple,
                        modifier = Modifier.weight(1f)
                    )
                    QuickStat(
                        label = "Sistemas",
                        value = "3",
                        color = NoxCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (machines.isEmpty()) {
                item { EmptyState(onNewVm = onNewVm) }
            } else {
                item {
                    Text(
                        text = "MIS MÁQUINAS",
                        style = MaterialTheme.typography.labelLarge,
                        color = NoxTextHint,
                        letterSpacing = 2.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(machines, key = { it.id }) { vm ->
                    VmCard(
                        vm = vm,
                        onStart = { onStartVm(vm) },
                        onStop = { onStopVm(vm) },
                        onDelete = { onDeleteVm(vm) },
                        onClick = { onVmClick(vm) }
                    )
                }
            }

            item { Spacer(Modifier.height(100.dp)) }
        }

        // FAB
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            LargeFloatingActionButton(
                onClick = onNewVm,
                shape = RoundedCornerShape(20.dp),
                containerColor = Color.Transparent,
                modifier = Modifier
                    .background(
                        brush = Brush.linearGradient(listOf(NoxPurple, NoxPink)),
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Nueva VM",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbMove"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Purple orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NoxPurple.copy(alpha = 0.15f), Color.Transparent),
                center = Offset(
                    w * 0.2f + sin(Math.toRadians(offset.toDouble())).toFloat() * w * 0.1f,
                    h * 0.15f
                ),
                radius = w * 0.5f
            ),
            center = Offset(
                w * 0.2f + sin(Math.toRadians(offset.toDouble())).toFloat() * w * 0.1f,
                h * 0.15f
            ),
            radius = w * 0.5f
        )

        // Cyan orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NoxCyan.copy(alpha = 0.08f), Color.Transparent),
                center = Offset(
                    w * 0.8f + sin(Math.toRadians((offset + 120).toDouble())).toFloat() * w * 0.08f,
                    h * 0.6f
                ),
                radius = w * 0.4f
            ),
            center = Offset(
                w * 0.8f + sin(Math.toRadians((offset + 120).toDouble())).toFloat() * w * 0.08f,
                h * 0.6f
            ),
            radius = w * 0.4f
        )

        // Pink orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NoxPink.copy(alpha = 0.06f), Color.Transparent),
                center = Offset(
                    w * 0.5f,
                    h * 0.9f + sin(Math.toRadians((offset + 240).toDouble())).toFloat() * h * 0.05f
                ),
                radius = w * 0.35f
            ),
            center = Offset(
                w * 0.5f,
                h * 0.9f + sin(Math.toRadians((offset + 240).toDouble())).toFloat() * h * 0.05f
            ),
            radius = w * 0.35f
        )
    }
}

@Composable
private fun QuickStat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.08f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = NoxTextHint,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun EmptyState(onNewVm: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Animated icon
        val infiniteTransition = rememberInfiniteTransition(label = "empty")
        val scale by infiniteTransition.animateFloat(
            initialValue = 0.95f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )

        Box(
            modifier = Modifier
                .size((80 * scale).dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    brush = Brush.linearGradient(listOf(NoxPurple.copy(alpha = 0.2f), NoxCyan.copy(alpha = 0.2f)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("💻", fontSize = 40.sp)
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Crea tu primera VM",
            style = MaterialTheme.typography.headlineMedium,
            color = NoxTextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Corre Windows, Kali Linux o Ubuntu\ndirectamente en tu dispositivo",
            style = MaterialTheme.typography.bodyMedium,
            color = NoxTextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
        Spacer(Modifier.height(28.dp))

        Surface(
            onClick = onNewVm,
            shape = RoundedCornerShape(16.dp),
            color = Color.Transparent,
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(listOf(NoxPurple, NoxPink)),
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Add, null, tint = Color.White, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    "Comenzar",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

private val EaseInOutSine = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)
