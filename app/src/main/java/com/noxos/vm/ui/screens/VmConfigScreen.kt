package com.noxos.vm.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Rocket
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noxos.vm.data.model.OsType
import com.noxos.vm.ui.theme.*

@Composable
fun VmConfigScreen(
    osType: OsType,
    onCreateVm: (name: String, ramMb: Int, diskGb: Int, cpuCores: Int) -> Unit,
    onBack: () -> Unit
) {
    var vmName by remember { mutableStateOf("Mi ${osType.displayName}") }
    var ramMb by remember { mutableFloatStateOf(osType.defaultRamMb.toFloat()) }
    var diskGb by remember { mutableFloatStateOf(osType.defaultDiskGb.toFloat()) }
    var cpuCores by remember { mutableFloatStateOf(osType.defaultCpuCores.toFloat()) }

    Box(modifier = Modifier.fillMaxSize().background(NoxBlack)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(24.dp))

            // Top bar
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = NoxGlass,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.ArrowBack, "Volver", tint = NoxTextSecondary)
                    }
                }
                Spacer(Modifier.width(16.dp))
                Text(
                    text = "Configurar VM",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NoxTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(24.dp))

            // OS Header card
            val shape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(
                        brush = Brush.horizontalGradient(
                            listOf(NoxPurple.copy(alpha = 0.12f), NoxCyan.copy(alpha = 0.08f))
                        )
                    )
                    .border(1.dp, Brush.linearGradient(listOf(NoxBorderLight, Color.Transparent)), shape)
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(NoxElevated.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(osType.iconEmoji, fontSize = 34.sp)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(
                            osType.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = NoxTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = NoxGreen.copy(alpha = 0.12f)
                        ) {
                            Text(
                                "Config recomendada aplicada",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontSize = 12.sp,
                                color = NoxGreen,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // VM Name
            OutlinedTextField(
                value = vmName,
                onValueChange = { vmName = it },
                label = { Text("Nombre de la VM") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NoxPurple,
                    unfocusedBorderColor = NoxBorder,
                    cursorColor = NoxCyan,
                    focusedLabelColor = NoxPurple,
                    unfocusedLabelColor = NoxTextHint,
                    focusedTextColor = NoxTextPrimary,
                    unfocusedTextColor = NoxTextPrimary
                )
            )

            Spacer(Modifier.height(28.dp))

            // Sliders
            ConfigSlider(
                icon = Icons.Default.Memory,
                label = "Memoria RAM",
                value = ramMb,
                onValueChange = { ramMb = it },
                valueRange = 512f..4096f,
                steps = 6,
                valueLabel = "${ramMb.toInt()} MB",
                accentColor = NoxCyan
            )
            Spacer(Modifier.height(14.dp))
            ConfigSlider(
                icon = Icons.Default.SdStorage,
                label = "Almacenamiento",
                value = diskGb,
                onValueChange = { diskGb = it },
                valueRange = 8f..64f,
                steps = 6,
                valueLabel = "${diskGb.toInt()} GB",
                accentColor = NoxPurple
            )
            Spacer(Modifier.height(14.dp))
            ConfigSlider(
                icon = Icons.Default.Speed,
                label = "Núcleos CPU",
                value = cpuCores,
                onValueChange = { cpuCores = it },
                valueRange = 1f..4f,
                steps = 2,
                valueLabel = "${cpuCores.toInt()} cores",
                accentColor = NoxPink
            )

            Spacer(Modifier.height(36.dp))

            // Create button
            Surface(
                onClick = { onCreateVm(vmName, ramMb.toInt(), diskGb.toInt(), cpuCores.toInt()) },
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(
                        brush = Brush.horizontalGradient(listOf(NoxPurple, NoxPink)),
                        shape = RoundedCornerShape(18.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Rocket, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Crear máquina virtual",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun ConfigSlider(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    valueLabel: String,
    accentColor: Color
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NoxCardSurface)
            .border(1.dp, NoxBorderLight, shape)
            .padding(18.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = accentColor, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Text(label, style = MaterialTheme.typography.titleMedium, color = NoxTextPrimary)
                Spacer(Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = valueLabel,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                steps = steps,
                colors = SliderDefaults.colors(
                    thumbColor = accentColor,
                    activeTrackColor = accentColor,
                    inactiveTrackColor = NoxBorder
                )
            )
        }
    }
}
