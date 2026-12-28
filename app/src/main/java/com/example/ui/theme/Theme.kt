package com.example.ui.theme

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import java.util.Locale

private val KalimaDarkColorScheme = darkColorScheme(
    primary = OrchidGlow,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepPlum,
    onPrimaryContainer = SoftLavender,
    secondary = AmethystPrimary,
    onSecondary = ObsidianBlack,
    secondaryContainer = VelvetElevated,
    onSecondaryContainer = SoftLavender,
    tertiary = ChampagneAccent,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = InkWhite,
    surface = DeepVoid,
    onSurface = InkWhite,
    surfaceVariant = MidnightSurface,
    onSurfaceVariant = MutedLilac,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = DeepVoid,
    surfaceContainer = MidnightSurface,
    surfaceContainerHigh = VelvetCard,
    surfaceContainerHighest = VelvetElevated,
    outline = PlumHairline,
    outlineVariant = VelvetElevated,
    error = RoseFavorite,
    onError = ObsidianBlack
)

private val KalimaLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = PearlSurface,
    primaryContainer = LavenderContainer,
    onPrimaryContainer = DeepPlum,
    secondary = AmethystPrimary,
    onSecondary = PearlSurface,
    secondaryContainer = LavenderTint,
    onSecondaryContainer = LightOnSurface,
    tertiary = LightRoseFavorite,
    onTertiary = PearlSurface,
    background = PearlBackground,
    onBackground = LightOnSurface,
    surface = PearlSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LavenderTint,
    onSurfaceVariant = LightMutedText,
    surfaceContainerLowest = PearlSurface,
    surfaceContainerLow = PearlBackground,
    surfaceContainer = LavenderTint,
    surfaceContainerHigh = LavenderContainer,
    surfaceContainerHighest = LightOutline,
    outline = LightOutline,
    outlineVariant = LavenderContainer,
    error = LightRoseFavorite,
    onError = PearlSurface
)

val KalimaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun KalimaTheme(
    darkTheme: Boolean = true,
    languageCode: String = "ar",
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) KalimaDarkColorScheme else KalimaLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current
    val locale = remember(languageCode) { Locale(languageCode) }
    val localizedConfig = remember(baseConfig, locale) {
        Configuration(baseConfig).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }
    val localizedContext: Context = remember(baseContext, localizedConfig) {
        baseContext.createConfigurationContext(localizedConfig)
    }
    val layoutDirection = if (languageCode == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfig,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KalimaTypography,
            shapes = KalimaShapes,
            content = content
        )
    }
}
