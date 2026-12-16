package com.example.qrcontrol.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = SiscomAccent,
    secondary = SiscomSecondaryText,
    tertiary = SiscomBorder,
    background = SiscomBackground,
    surface = SiscomPanel,
    onPrimary = SiscomPrimaryText,
    onSecondary = SiscomBackground,
    onTertiary = SiscomBackground,
    onBackground = SiscomPrimaryText,
    onSurface = SiscomPrimaryText,
)

private val LightColorScheme = lightColorScheme(
    primary = SiscomAccent,
    secondary = SiscomPanel,
    tertiary = SiscomBorder,
    background = SiscomPrimaryText,
    surface = SiscomSecondaryText,
    onPrimary = SiscomPrimaryText,
    onSecondary = SiscomPrimaryText,
    onTertiary = SiscomPrimaryText,
    onBackground = SiscomBackground,
    onSurface = SiscomBackground
)

@Composable
fun QRControlTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && dynamicColor -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}