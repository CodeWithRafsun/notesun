package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = ChalkWhite,
    onPrimary = ObsidianBlack,
    primaryContainer = GraphiteHighest,
    onPrimaryContainer = ChalkWhite,
    secondary = SilverMuted,
    onSecondary = ObsidianBlack,
    secondaryContainer = GraphiteElevated,
    onSecondaryContainer = ChalkWhite,
    tertiary = VaultEmerald,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = ChalkWhite,
    surface = CharcoalSurface,
    onSurface = ChalkWhite,
    surfaceVariant = GraphiteElevated,
    onSurfaceVariant = SilverMuted,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = Color(0xFF101012),
    surfaceContainer = CharcoalSurface,
    surfaceContainerHigh = GraphiteElevated,
    surfaceContainerHighest = GraphiteHighest,
    outline = HairlineDark,
    outlineVariant = HairlineDarkStrong,
    error = VaultCrimson,
    onError = ChalkWhite,
    errorContainer = Color(0xFF2D1214),
    onErrorContainer = Color(0xFFFCA5A5)
)

private val LightColorScheme = lightColorScheme(
    primary = InkBlack,
    onPrimary = PureWhite,
    primaryContainer = MistHighest,
    onPrimaryContainer = InkBlack,
    secondary = SlateMuted,
    onSecondary = PureWhite,
    secondaryContainer = MistSurface,
    onSecondaryContainer = InkBlack,
    tertiary = VaultEmeraldDark,
    onTertiary = PureWhite,
    background = SmokeWhite,
    onBackground = InkBlack,
    surface = PureWhite,
    onSurface = InkBlack,
    surfaceVariant = MistSurface,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = SmokeWhite,
    surfaceContainer = PureWhite,
    surfaceContainerHigh = MistSurface,
    surfaceContainerHighest = MistHighest,
    outline = HairlineLight,
    outlineVariant = HairlineLightStrong,
    error = VaultCrimsonDark,
    onError = PureWhite,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B)
)

val NoteSunShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

data class NoteSunExtraColors(
    val isDark: Boolean,
    val glassSurface: Color,
    val glassBorder: Color,
    val warning: Color,
    val success: Color,
    val syntaxKeyword: Color,
    val syntaxString: Color,
    val syntaxNumber: Color,
    val syntaxComment: Color,
    val syntaxType: Color
)

val LocalNoteSunColors = staticCompositionLocalOf {
    NoteSunExtraColors(
        isDark = true,
        glassSurface = Color(0xCC161619),
        glassBorder = Color(0x38FFFFFF),
        warning = VaultAmber,
        success = VaultEmerald,
        syntaxKeyword = SyntaxKeywordDark,
        syntaxString = SyntaxStringDark,
        syntaxNumber = SyntaxNumberDark,
        syntaxComment = SyntaxCommentDark,
        syntaxType = SyntaxTypeDark
    )
}

@Composable
fun NoteSunTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }
    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme
    val extras = if (useDark) {
        NoteSunExtraColors(
            isDark = true,
            glassSurface = Color(0xD9161618),
            glassBorder = Color(0x2EFFFFFF),
            warning = VaultAmber,
            success = VaultEmerald,
            syntaxKeyword = SyntaxKeywordDark,
            syntaxString = SyntaxStringDark,
            syntaxNumber = SyntaxNumberDark,
            syntaxComment = SyntaxCommentDark,
            syntaxType = SyntaxTypeDark
        )
    } else {
        NoteSunExtraColors(
            isDark = false,
            glassSurface = Color(0xE6FFFFFF),
            glassBorder = Color(0x1F000000),
            warning = VaultAmberDark,
            success = VaultEmeraldDark,
            syntaxKeyword = SyntaxKeywordLight,
            syntaxString = SyntaxStringLight,
            syntaxNumber = SyntaxNumberLight,
            syntaxComment = SyntaxCommentLight,
            syntaxType = SyntaxTypeLight
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !useDark
                controller.isAppearanceLightNavigationBars = !useDark
            }
        }
    }

    CompositionLocalProvider(LocalNoteSunColors provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NoteSunTypography,
            shapes = NoteSunShapes,
            content = content
        )
    }
}
