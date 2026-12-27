package com.noxos.vm.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    vm: VirtualMachine,
    onBack: () -> Unit,
    onToggleRun: () -> Unit
) {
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
                            Icon(Icons.Default.Stop, "Detener", tint = NoxRed)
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
            // VM Display area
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
                    // VNC display placeholder
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = NoxCyan)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Conectando al display...",
                            color = NoxTextSecondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "La pantalla de la VM aparecerá aquí",
                            color = NoxTextHint,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🖥️", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "VM detenida",
                            style = MaterialTheme.typography.titleMedium,
                            color = NoxTextSecondary
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onToggleRun,
                            colors = ButtonDefaults.buttonColors(containerColor = NoxPurple),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, null, Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Iniciar VM")
                        }
                    }
                }
            }

            // Bottom toolbar
            Surface(
                color = NoxDarkSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ToolbarButton(Icons.Default.Keyboard, "Teclado")
                    ToolbarButton(Icons.Default.Mouse, "Mouse")
                    ToolbarButton(Icons.Default.Fullscreen, "Pantalla")
                    ToolbarButton(Icons.Default.Info, "Info")
                }
            }
        }
    }
}

@Composable
private fun ToolbarButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = { }) {
            Icon(icon, label, tint = NoxTextSecondary)
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = NoxTextHint)
    }
}
