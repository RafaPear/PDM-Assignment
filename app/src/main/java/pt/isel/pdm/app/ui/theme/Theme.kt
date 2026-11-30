package pt.isel.pdm.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private object ThemeColors {
    val White = Color.White
    val BrandPrimary = Color(0xFF6750A4)
    val BrandPrimaryLight = Color(0xFFD0BCFF)
    val BrandPrimaryContainer = Color(0xFF7F56D9)
    val DarkOnPrimary = Color(0xFF381E72)
    val DarkSecondary = Color(0xFFCCC2DC)
    val LightSecondary = Color(0xFF625b71)
    val DarkBackground = Color(0xFF171717)
    val DarkSurface = Color(0xFF212121)
    val DarkSurfaceVariant = Color(0xFF2F2F2F)
    val DarkText = Color(0xFFECECF1)
    val DarkSecondaryText = Color(0xFFC5C5D2)
    val LightBackground = Color(0xFFFFFFFF)
    val LightSurface = Color(0xFFF9F9F9)
    val LightSurfaceVariant = Color(0xFFF4F4F4)
    val LightText = Color(0xFF0D0D0D)
    val LightSecondaryText = Color(0xFF666666)
}

private val DarkColorScheme = darkColorScheme(
    primary = ThemeColors.BrandPrimaryLight,
    onPrimary = ThemeColors.DarkOnPrimary,
    primaryContainer = ThemeColors.BrandPrimaryContainer,
    onPrimaryContainer = ThemeColors.White,
    secondary = ThemeColors.DarkSecondary,
    tertiary = ThemeColors.BrandPrimary,
    onTertiary = ThemeColors.White,
    background = ThemeColors.DarkBackground,
    onBackground = ThemeColors.DarkText,
    surface = ThemeColors.DarkSurface,
    onSurface = ThemeColors.DarkText,
    surfaceVariant = ThemeColors.DarkSurfaceVariant,
    onSurfaceVariant = ThemeColors.DarkSecondaryText,
    secondaryContainer = ThemeColors.DarkSurface,
    onSecondaryContainer = ThemeColors.DarkText,
    inverseOnSurface = ThemeColors.DarkSurfaceVariant,
)

private val LightColorScheme = lightColorScheme(
    primary = ThemeColors.BrandPrimary,
    onPrimary = ThemeColors.White,
    primaryContainer = ThemeColors.BrandPrimary,
    onPrimaryContainer = ThemeColors.White,
    secondary = ThemeColors.LightSecondary,
    tertiary = ThemeColors.BrandPrimary,
    onTertiary = ThemeColors.White,
    background = ThemeColors.LightBackground,
    onBackground = ThemeColors.LightText,
    surface = ThemeColors.LightSurface,
    onSurface = ThemeColors.LightText,
    surfaceVariant = ThemeColors.LightSurfaceVariant,
    onSurfaceVariant = ThemeColors.LightSecondaryText,
    secondaryContainer = ThemeColors.LightSurface,
    onSecondaryContainer = ThemeColors.LightText,
    inverseOnSurface = ThemeColors.LightSurfaceVariant,
)

@Composable
fun PDMAssignmentTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val spacing = Spacing()
    val dimensions = Dimensions()

    CompositionLocalProvider(
        LocalSpacing provides spacing,
        LocalDimensions provides dimensions
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
