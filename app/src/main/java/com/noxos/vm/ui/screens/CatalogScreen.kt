package com.noxos.vm.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noxos.vm.data.model.OsType
import com.noxos.vm.ui.components.OsCard
import com.noxos.vm.ui.theme.*

@Composable
fun CatalogScreen(
    onOsSelected: (OsType) -> Unit,
    onBack: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(NoxBlack)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(Modifier.height(8.dp))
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
                    Column {
                        Text(
                            text = "Elegir sistema",
                            style = MaterialTheme.typography.headlineMedium,
                            color = NoxTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Selecciona el OS que quieres correr",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NoxTextSecondary
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "SISTEMAS DISPONIBLES",
                    style = MaterialTheme.typography.labelLarge,
                    color = NoxTextHint,
                    letterSpacing = 2.sp
                )
            }

            items(OsType.entries.toList()) { os ->
                OsCard(osType = os, onClick = { onOsSelected(os) })
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}
