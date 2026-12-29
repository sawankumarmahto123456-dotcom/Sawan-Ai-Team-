package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val SawanDarkColorScheme = darkColorScheme(
    primary = PurpleNeon,
    onPrimary = ObsidianBlack,
    primaryContainer = PurpleDeepContainer,
    onPrimaryContainer = TextPrimary,
    secondary = RoyalGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = BrightGold,
    tertiary = CyberCyan,
    onTertiary = ObsidianBlack,
    tertiaryContainer = CyanContainer,
    onTertiaryContainer = TextPrimary,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = MidnightNavy,
    onSurface = TextPrimary,
    surfaceVariant = StudioNavyCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = MidnightNavy,
    surfaceContainer = StudioNavyCard,
    surfaceContainerHigh = StudioNavyElevated,
    surfaceContainerHighest = StudioNavyHigh,
    outline = OutlineGlow,
    outlineVariant = OutlineSubtle,
    error = CoralError,
    onError = ObsidianBlack,
    errorContainer = ErrorContainer,
    onErrorContainer = CoralError
)

val SawanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SawanAIStudioTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = SawanDarkColorScheme,
        typography = SawanTypography,
        shapes = SawanShapes,
        content = content
    )
}
