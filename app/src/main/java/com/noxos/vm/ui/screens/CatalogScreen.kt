package com.noxos.vm.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noxos.vm.data.model.OsType
import com.noxos.vm.ui.components.OsCard
import com.noxos.vm.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun CatalogScreen(
    onOsSelected: (OsType) -> Unit,
    onBack: () -> Unit
) {
    var headerVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { headerVisible = true }

    Box(modifier = Modifier.fillMaxSize().background(NoxBlack)) {
        // Subtle animated background
        val phase by rememberInfiniteTransition(label = "cat").animateFloat(
            initialValue = 0f, targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(25000, easing = LinearEasing), RepeatMode.Restart),
            label = "catPhase"
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = NoxCyan.copy(alpha = 0.06f),
                radius = 300f,
                center = Offset(
                    size.width * 0.7f + sin(Math.toRadians(phase.toDouble())).toFloat() * 40f,
                    size.height * 0.3f
                )
            )
            drawCircle(
                color = NoxPurple.copy(alpha = 0.05f),
                radius = 250f,
                center = Offset(
                    size.width * 0.2f,
                    size.height * 0.7f + sin(Math.toRadians((phase + 180).toDouble())).toFloat() * 30f
                )
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AnimatedVisibility(
                    visible = headerVisible,
                    enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { -it / 2 }
                ) {
                    Column {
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
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    style = TextStyle(
                                        brush = Brush.horizontalGradient(listOf(NoxCyan, NoxPurple))
                                    )
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Selecciona el OS que quieres correr",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NoxTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(
                    visible = headerVisible,
                    enter = fadeIn(tween(400, delayMillis = 200))
                ) {
                    Column {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "SISTEMAS DISPONIBLES",
                            style = MaterialTheme.typography.labelLarge,
                            color = NoxTextHint,
                            letterSpacing = 2.sp
                        )
                    }
                }
            }

            itemsIndexed(OsType.entries.toList()) { index, os ->
                val cardVisible = remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    delay(300L + index * 120L)
                    cardVisible.value = true
                }
                AnimatedVisibility(
                    visible = cardVisible.value,
                    enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { it / 3 } + scaleIn(tween(400), initialScale = 0.95f)
                ) {
                    OsCard(osType = os, onClick = { onOsSelected(os) })
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}
