package com.noxos.vm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.noxos.vm.data.repository.VmRepository
import com.noxos.vm.engine.QemuEngine
import com.noxos.vm.ui.navigation.NoxNavigation
import com.noxos.vm.ui.theme.*
import com.noxos.vm.update.AppUpdate
import com.noxos.vm.update.UpdateChecker
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val repository = VmRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val engine = QemuEngine(this)

        setContent {
            NoxOSTheme {
                var isExtracting by remember { mutableStateOf(!engine.isQemuInstalled()) }
                var availableUpdate by remember { mutableStateOf<AppUpdate?>(null) }
                val scope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    if (!engine.isQemuInstalled()) {
                        engine.extractQemuFiles()
                        isExtracting = false
                    }
                    availableUpdate = UpdateChecker.checkForUpdate()
                }

                Box(Modifier.fillMaxSize()) {
                    NoxNavigation(repository = repository)

                    if (isExtracting) {
                        Dialog(onDismissRequest = {}) {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = NoxDarkSurface,
                                tonalElevation = 8.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(
                                        color = NoxPurple,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(Modifier.height(20.dp))
                                    Text(
                                        "Preparando NoxOS...",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NoxTextPrimary
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "Extrayendo motor QEMU",
                                        fontSize = 14.sp,
                                        color = NoxTextSecondary
                                    )
                                }
                            }
                        }
                    }

                    availableUpdate?.let { update ->
                        Dialog(onDismissRequest = { availableUpdate = null }) {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = NoxDarkSurface,
                                tonalElevation = 8.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "Actualizacion disponible",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NoxTextPrimary
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "v${update.versionName}",
                                        fontSize = 16.sp,
                                        color = NoxCyan
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        update.releaseNotes.take(200),
                                        fontSize = 13.sp,
                                        color = NoxTextSecondary
                                    )
                                    Spacer(Modifier.height(24.dp))
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                UpdateChecker.downloadUpdate(this@MainActivity, update)
                                            }
                                            availableUpdate = null
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NoxPurple
                                        )
                                    ) {
                                        Text(
                                            "Actualizar",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    TextButton(onClick = { availableUpdate = null }) {
                                        Text(
                                            "Despues",
                                            color = NoxTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
