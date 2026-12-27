package com.noxos.vm.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.ExperimentalFoundationApi
import com.noxos.vm.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

data class OnboardingPage(
    val emoji: String,
    val title: String,
    val subtitle: String,
    val gradientColors: List<Color>
)

@OptIn(ExperimentalFoundationApi::class, ExperimentalAnimationApi::class)
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pages = listOf(
        OnboardingPage(
            emoji = "\uD83D\uDE80",
            title = "Bienvenido a NoxOS",
            subtitle = "Tu PC virtual de bolsillo. Corre sistemas operativos completos directamente en tu Android.",
            gradientColors = listOf(NoxPurple, NoxCyan)
        ),
        OnboardingPage(
            emoji = "\uD83D\uDDA5\uFE0F",
            title = "Windows, Linux y mas",
            subtitle = "Elige entre Windows, Kali Linux o Ubuntu. Descarga con un toque desde fuentes oficiales.",
            gradientColors = listOf(NoxCyan, NoxGreen)
        ),
        OnboardingPage(
            emoji = "\u2699\uFE0F",
            title = "Motor QEMU",
            subtitle = "Emulacion completa de hardware con QEMU. Configura RAM, CPU y disco a tu gusto.",
            gradientColors = listOf(NoxPink, NoxPurple)
        ),
        OnboardingPage(
            emoji = "\u26A1",
            title = "Listo para empezar",
            subtitle = "Sin root, sin cables, sin complicaciones. Solo instala, elige tu sistema y listo.",
            gradientColors = listOf(NoxPurple, NoxPink, NoxCyan)
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val bgPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoxBlack)
    ) {
        // Animated background orbs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val page = pages[pagerState.currentPage]
            val rad = bgPhase * (Math.PI / 180f).toFloat()

            drawCircle(
                color = page.gradientColors[0].copy(alpha = 0.08f),
                radius = 300f,
                center = Offset(
                    size.width * 0.3f + sin(rad) * 60f,
                    size.height * 0.25f + cos(rad) * 40f
                )
            )
            drawCircle(
                color = page.gradientColors.last().copy(alpha = 0.06f),
                radius = 250f,
                center = Offset(
                    size.width * 0.7f + cos(rad * 0.7f) * 50f,
                    size.height * 0.65f + sin(rad * 0.7f) * 30f
                )
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                OnboardingPageContent(pages[pageIndex], bgPhase)
            }

            // Page indicators
            Row(
                modifier = Modifier.padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                pages.forEachIndexed { index, page ->
                    val isSelected = pagerState.currentPage == index
                    val dotWidth by animateDpAsState(
                        targetValue = if (isSelected) 28.dp else 8.dp,
                        animationSpec = spring(dampingRatio = 0.6f, stiffness = 300f),
                        label = "dot"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (isSelected) page.gradientColors[0] else NoxTextHint,
                        label = "dotColor"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(dotWidth)
                            .background(dotColor, CircleShape)
                    )
                }
            }

            // Bottom buttons
            val isLastPage = pagerState.currentPage == pages.lastIndex
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isLastPage) {
                    TextButton(onClick = onFinish) {
                        Text("Saltar", color = NoxTextSecondary, fontSize = 15.sp)
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }

                Button(
                    onClick = {
                        if (isLastPage) {
                            onFinish()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    modifier = Modifier.height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    pages[pagerState.currentPage].gradientColors
                                ),
                                RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 36.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (isLastPage) "Empezar" else "Siguiente",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage, phase: Float) {
    val enterAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        enterAnim.animateTo(1f, animationSpec = tween(600, easing = EaseOutCubic))
    }

    val emojiScale by rememberInfiniteTransition(label = "emoji").animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emojiPulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 36.dp)
            .alpha(enterAnim.value),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Glowing emoji circle
        Box(contentAlignment = Alignment.Center) {
            // Glow behind
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .scale(emojiScale * 1.3f)
                    .blur(40.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                page.gradientColors[0].copy(alpha = 0.3f),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )
            // Emoji circle
            Surface(
                modifier = Modifier
                    .size(120.dp)
                    .scale(emojiScale),
                shape = CircleShape,
                color = NoxCardSurface,
                border = ButtonDefaults.outlinedButtonBorder,
                tonalElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        page.emoji,
                        fontSize = 52.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(48.dp))

        Text(
            text = page.title,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            style = TextStyle(
                brush = Brush.horizontalGradient(page.gradientColors)
            ),
            letterSpacing = (-0.5).sp
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = page.subtitle,
            fontSize = 16.sp,
            color = NoxTextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}
