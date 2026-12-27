package com.noxos.vm.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noxos.vm.data.model.VirtualMachine
import com.noxos.vm.data.model.VmStatus
import com.noxos.vm.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VmDisplayScreen(
    vm: VirtualMachine?,
    onBack: () -> Unit,
    onToggleRun: () -> Unit
) {
    if (vm == null) {
        VmNotFoundScreen(onBack = onBack)
        return
    }

    Scaffold(
        containerColor = NoxBlack,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(vm.osType.iconEmoji, fontSize = 20.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(vm.name, fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleRun) {
                        if (vm.status == VmStatus.RUNNING) {
                            Icon(Icons.Default.Close, "Detener", tint = NoxRed)
                        } else {
                            Icon(Icons.Default.PlayArrow, "Iniciar", tint = NoxGreen)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NoxDarkSurface,
                    titleContentColor = NoxTextPrimary,
                    navigationIconContentColor = NoxTextSecondary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NoxDarkSurface),
                contentAlignment = Alignment.Center
            ) {
                if (vm.status == VmStatus.RUNNING) {
                    RunningVmDisplay(vm)
                } else {
                    StoppedVmDisplay(onToggleRun)
                }
            }

            // Bottom info bar
            Surface(
                color = NoxDarkSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    InfoChip("${vm.ramMb} MB", "RAM", NoxCyan)
                    InfoChip("${vm.diskGb} GB", "Disco", NoxPurple)
                    InfoChip("${vm.cpuCores}", "CPU", NoxPink)
                    InfoChip(vm.osType.displayName, "OS", NoxGreen)
                }
            }
        }
    }
}

@Composable
private fun RunningVmDisplay(vm: VirtualMachine) {
    val pulseAlpha by rememberInfiniteTransition(label = "vmRun").animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(32.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .blur(20.dp)
                    .background(
                        NoxGreen.copy(alpha = pulseAlpha * 0.3f),
                        RoundedCornerShape(20.dp)
                    )
            )
            Text(vm.osType.iconEmoji, fontSize = 48.sp)
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "VM en ejecucion",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = NoxGreen
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "El motor QEMU esta ejecutando ${vm.osType.displayName}.\nLa pantalla VNC se conectara aqui.",
            color = NoxTextSecondary,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(16.dp))
        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = NoxGreen,
            trackColor = NoxGreen.copy(alpha = 0.1f)
        )
    }
}

@Composable
private fun StoppedVmDisplay(onToggleRun: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "\uD83D\uDDA5\uFE0F", fontSize = 48.sp)
        Spacer(Modifier.height(12.dp))
        Text(
            "VM detenida",
            style = MaterialTheme.typography.titleMedium,
            color = NoxTextSecondary
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onToggleRun,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(listOf(NoxPurple, NoxPink)),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PlayArrow, null, Modifier.size(20.dp), tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Iniciar VM", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun VmNotFoundScreen(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoxBlack),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("\u26A0\uFE0F", fontSize = 48.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                "VM no encontrada",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = NoxTextPrimary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "La maquina virtual ya no existe.\nCrea una nueva desde el inicio.",
                color = NoxTextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = NoxPurple),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Volver al inicio", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun InfoChip(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, fontSize = 10.sp, color = NoxTextHint)
    }
}
