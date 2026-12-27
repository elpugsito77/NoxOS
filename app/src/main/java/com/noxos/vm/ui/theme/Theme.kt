package com.noxos.vm.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import com.google.accompanist.systemuicontroller.rememberSystemUiController

private val NoxColorScheme = darkColorScheme(
    primary = NoxPurple,
    onPrimary = Color.White,
    primaryContainer = NoxPurpleDeep,
    onPrimaryContainer = NoxPurpleBright,
    secondary = NoxCyan,
    onSecondary = NoxBlack,
    secondaryContainer = NoxCyanDark,
    tertiary = NoxPink,
    onTertiary = Color.White,
    background = NoxBlack,
    onBackground = NoxTextPrimary,
    surface = NoxDarkSurface,
    onSurface = NoxTextPrimary,
    surfaceVariant = NoxCardSurface,
    onSurfaceVariant = NoxTextSecondary,
    outline = NoxBorder,
    outlineVariant = NoxBorderLight,
    error = NoxRed,
    onError = Color.White
)

@Composable
fun NoxOSTheme(content: @Composable () -> Unit) {
    val systemUiController = rememberSystemUiController()
    SideEffect {
        systemUiController.setSystemBarsColor(
            color = Color.Transparent,
            darkIcons = false
        )
    }

    MaterialTheme(
        colorScheme = NoxColorScheme,
        typography = NoxTypography,
        content = content
    )
}
