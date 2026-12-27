package com.noxos.vm.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noxos.vm.ui.theme.*

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(NoxBlack)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(24.dp))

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
                    "Ajustes",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NoxTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(28.dp))

            // App info card
            val shape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(
                        brush = Brush.horizontalGradient(
                            listOf(NoxPurple.copy(alpha = 0.1f), NoxPink.copy(alpha = 0.08f))
                        )
                    )
                    .border(1.dp, NoxBorderLight, shape)
                    .padding(24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                brush = Brush.linearGradient(listOf(NoxPurple, NoxPink))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("◆", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(
                            "NoxOS",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = NoxTextPrimary
                        )
                        Text("v1.0.0 • QEMU Engine", fontSize = 13.sp, color = NoxTextSecondary)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            SectionTitle("GENERAL")
            SettingsItem(Icons.Default.Storage, "Almacenamiento", "Gestionar espacio de VMs", NoxCyan)
            SettingsItem(Icons.Default.Speed, "Rendimiento", "CPU y memoria", NoxPurple)
            SettingsItem(Icons.Default.Download, "Descargas", "Carpeta y límites", NoxGreen)

            Spacer(Modifier.height(20.dp))

            SectionTitle("APARIENCIA")
            SettingsItem(Icons.Default.DarkMode, "Tema", "Oscuro (NoxOS)", NoxPink)
            SettingsItem(Icons.Default.Language, "Idioma", "Español", NoxOrange)

            Spacer(Modifier.height(20.dp))

            SectionTitle("ACERCA DE")
            SettingsItem(Icons.Default.Info, "Versión", "v1.0.0", NoxCyan)
            SettingsItem(Icons.Default.Code, "Código fuente", "GPL — QEMU", NoxPurple)
            SettingsItem(Icons.Default.Shield, "Privacidad", "Política de privacidad", NoxGreen)

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = NoxTextHint,
        letterSpacing = 2.sp,
        modifier = Modifier.padding(vertical = 10.dp)
    )
}

@Composable
private fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = shape,
        color = NoxCardSurface
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = accentColor, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, color = NoxTextPrimary, fontWeight = FontWeight.Medium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = NoxTextHint)
            }
            Icon(Icons.Rounded.ChevronRight, null, tint = NoxTextMuted, modifier = Modifier.size(20.dp))
        }
    }
}
