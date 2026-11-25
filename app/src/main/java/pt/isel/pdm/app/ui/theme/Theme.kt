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

private val DarkColorScheme = darkColorScheme(
    primary = AppPurpleLight,
    onPrimary = Color(0xFF381E72),
    primaryContainer = AppPurpleContainer,
    onPrimaryContainer = Color.White,
    secondary = PurpleGrey80,
    tertiary = AppPurple,
    onTertiary = Color.White,
    background = ChatGptDarkBg,
    onBackground = ChatGptDarkText,
    surface = ChatGptDarkSurface,
    onSurface = ChatGptDarkText,
    surfaceVariant = ChatGptDarkSurfaceVariant,
    onSurfaceVariant = ChatGptDarkTextSecondary,
    secondaryContainer = ChatGptDarkSurface,
    onSecondaryContainer = ChatGptDarkText,
    inverseOnSurface = ChatGptDarkSurfaceVariant,
)

private val LightColorScheme = lightColorScheme(
    primary = AppPurple,
    onPrimary = Color.White,
    primaryContainer = AppPurple,
    onPrimaryContainer = Color.White,
    secondary = PurpleGrey40,
    tertiary = AppPurple,
    onTertiary = Color.White,
    background = ChatGptLightBg,
    onBackground = ChatGptLightText,
    surface = ChatGptLightSurface,
    onSurface = ChatGptLightText,
    surfaceVariant = ChatGptLightSurfaceVariant,
    onSurfaceVariant = ChatGptLightTextSecondary,
    secondaryContainer = ChatGptLightSurface,
    onSecondaryContainer = ChatGptLightText,
    inverseOnSurface = ChatGptLightSurfaceVariant,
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
