package com.noxos.vm.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noxos.vm.data.model.VirtualMachine
import com.noxos.vm.data.model.VmStatus
import com.noxos.vm.ui.theme.*
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VmDisplayScreen(
    vm: VirtualMachine?,
    onBack: () -> Unit,
    onToggleRun: () -> Unit,
    onIsoSelected: ((String) -> Unit)? = null
) {
    if (vm == null) {
        VmNotFoundScreen(onBack = onBack)
        return
    }

    val context = LocalContext.current
    val needsIso = vm.isoPath == null

    val isoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onIsoSelected?.invoke(uri.toString())
        }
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
                    if (!needsIso) {
                        IconButton(onClick = onToggleRun) {
                            if (vm.status == VmStatus.RUNNING) {
                                Icon(Icons.Default.Close, "Detener", tint = NoxRed)
                            } else {
                                Icon(Icons.Default.PlayArrow, "Iniciar", tint = NoxGreen)
                            }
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
                when {
                    needsIso -> InstallOsDisplay(
                        vm = vm,
                        onDownloadIso = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(vm.osType.downloadUrl))
                            context.startActivity(intent)
                        },
                        onSelectIso = {
                            isoPickerLauncher.launch("*/*")
                        },
                        onIsoFileSelected = { path ->
                            onIsoSelected?.invoke(path)
                        }
                    )
                    vm.status == VmStatus.RUNNING -> RunningVmDisplay(vm)
                    else -> StoppedVmDisplay(onToggleRun)
                }
            }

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

data class IsoFile(val name: String, val path: String, val sizeMb: Long)

private fun scanForIsoFiles(): List<IsoFile> {
    val results = mutableListOf<IsoFile>()
    val downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
    if (downloadDir.exists() && downloadDir.isDirectory) {
        downloadDir.listFiles()?.forEach { file ->
            if (file.isFile && (file.name.endsWith(".iso", ignoreCase = true) || file.name.endsWith(".img", ignoreCase = true))) {
                results.add(IsoFile(
                    name = file.name,
                    path = file.absolutePath,
                    sizeMb = file.length() / (1024 * 1024)
                ))
            }
        }
    }
    // Also check common alternate download locations
    val externalDir = Environment.getExternalStorageDirectory()
    val altDirs = listOf(
        File(externalDir, "Download"),
        File(externalDir, "Documents")
    )
    for (dir in altDirs) {
        if (dir.exists() && dir.isDirectory && dir.absolutePath != downloadDir.absolutePath) {
            dir.listFiles()?.forEach { file ->
                if (file.isFile && (file.name.endsWith(".iso", ignoreCase = true) || file.name.endsWith(".img", ignoreCase = true))) {
                    if (results.none { it.path == file.absolutePath }) {
                        results.add(IsoFile(
                            name = file.name,
                            path = file.absolutePath,
                            sizeMb = file.length() / (1024 * 1024)
                        ))
                    }
                }
            }
        }
    }
    return results.sortedByDescending { it.sizeMb }
}

@Composable
private fun InstallOsDisplay(
    vm: VirtualMachine,
    onDownloadIso: () -> Unit,
    onSelectIso: () -> Unit,
    onIsoFileSelected: (String) -> Unit
) {
    val foundIsos = remember { mutableStateOf(scanForIsoFiles()) }
    // Re-scan when composable is resumed
    LaunchedEffect(Unit) {
        foundIsos.value = scanForIsoFiles()
    }

    val pulseScale by rememberInfiniteTransition(label = "installPulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)),
            repeatMode = RepeatMode.Reverse
        ),
        label = "installScale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .blur(24.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(NoxOrange.copy(alpha = 0.3f), Color.Transparent)
                        ),
                        CircleShape
                    )
            )
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .scale(pulseScale)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(NoxOrange.copy(alpha = 0.15f), NoxYellow.copy(alpha = 0.08f))
                        )
                    )
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(NoxOrange.copy(alpha = 0.4f), NoxYellow.copy(alpha = 0.2f))),
                        RoundedCornerShape(24.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(vm.osType.iconEmoji, fontSize = 40.sp)
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "Instalar sistema operativo",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = NoxTextPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Descarga o selecciona la ISO de ${vm.osType.displayName}",
            color = NoxTextSecondary,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        // Show found ISOs
        if (foundIsos.value.isNotEmpty()) {
            Spacer(Modifier.height(24.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NoxGreen.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, null, tint = NoxGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "ISOs encontradas en tu dispositivo",
                        fontSize = 13.sp,
                        color = NoxGreen,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            foundIsos.value.forEach { iso ->
                IsoFileCard(
                    iso = iso,
                    onClick = { onIsoFileSelected(iso.path) }
                )
                Spacer(Modifier.height(8.dp))
            }
        }

        Spacer(Modifier.height(20.dp))

        // Refresh button
        OutlinedButton(
            onClick = { foundIsos.value = scanForIsoFiles() },
            shape = RoundedCornerShape(14.dp),
            border = ButtonDefaults.outlinedButtonBorder.copy(
                brush = Brush.linearGradient(listOf(NoxCyan.copy(alpha = 0.3f), NoxGreen.copy(alpha = 0.2f)))
            ),
            modifier = Modifier.fillMaxWidth(0.85f).height(44.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Refresh, null, Modifier.size(18.dp), tint = NoxCyan)
                Spacer(Modifier.width(8.dp))
                Text("Buscar ISOs de nuevo", color = NoxTextPrimary, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(12.dp))

        // Manual file picker
        OutlinedButton(
            onClick = onSelectIso,
            shape = RoundedCornerShape(14.dp),
            border = ButtonDefaults.outlinedButtonBorder.copy(
                brush = Brush.linearGradient(listOf(NoxPurple.copy(alpha = 0.5f), NoxCyan.copy(alpha = 0.3f)))
            ),
            modifier = Modifier.fillMaxWidth(0.85f).height(44.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FolderOpen, null, Modifier.size(18.dp), tint = NoxPurple)
                Spacer(Modifier.width(8.dp))
                Text("Buscar en otra carpeta", color = NoxTextPrimary, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(12.dp))

        // Download button
        Button(
            onClick = onDownloadIso,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.fillMaxWidth(0.85f).height(44.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(listOf(NoxOrange, NoxYellow)),
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Download, null, Modifier.size(18.dp), tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Descargar ${vm.osType.displayName}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun IsoFileCard(iso: IsoFile, onClick: () -> Unit) {
    val sizeText = if (iso.sizeMb >= 1024) {
        "%.1f GB".format(iso.sizeMb / 1024f)
    } else {
        "${iso.sizeMb} MB"
    }

    val shape = RoundedCornerShape(16.dp)
    Surface(
        onClick = onClick,
        shape = shape,
        color = NoxCardSurface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                Brush.linearGradient(listOf(NoxPurple.copy(alpha = 0.3f), NoxCyan.copy(alpha = 0.2f))),
                shape
            )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NoxPurple.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Album, null, tint = NoxPurple, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    iso.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NoxTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(sizeText, fontSize = 12.sp, color = NoxTextSecondary)
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.Transparent,
                modifier = Modifier.background(
                    Brush.horizontalGradient(listOf(NoxPurple, NoxCyan)),
                    RoundedCornerShape(10.dp)
                )
            ) {
                Text(
                    "Usar",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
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
