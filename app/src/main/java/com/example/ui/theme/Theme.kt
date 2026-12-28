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
    primary = MascotOrange,
    onPrimary = PureWhite,
    primaryContainer = SurfaceHeader,
    onPrimaryContainer = PureWhite,
    secondary = PureWhite,
    onSecondary = InkBlack,
    secondaryContainer = SurfaceChip,
    onSecondaryContainer = PureWhite,
    tertiary = StickerYellow,
    onTertiary = InkBlack,
    background = PureBlack,
    onBackground = PureWhite,
    surface = SurfaceDark,
    onSurface = PureWhite,
    surfaceVariant = SurfaceHeader,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = PureBlack,
    surfaceContainerLow = SurfaceIcon,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SurfaceChip,
    surfaceContainerHighest = SurfaceHeader,
    outline = SearchBorder,
    outlineVariant = TextFaint,
    error = VaultCrimson,
    onError = PureWhite,
    errorContainer = Color(0xFF2D1214),
    onErrorContainer = Color(0xFFFCA5A5)
)

private val LightColorScheme = lightColorScheme(
    primary = MascotOrange,
    onPrimary = PureWhite,
    primaryContainer = MistHighest,
    onPrimaryContainer = InkBlack,
    secondary = InkBlack,
    onSecondary = PureWhite,
    secondaryContainer = MistSurface,
    onSecondaryContainer = InkBlack,
    tertiary = StickerYellow,
    onTertiary = InkBlack,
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
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

data class NoteSunExtraColors(
    val isDark: Boolean,
    val surfaceHeader: Color,
    val surfaceChip: Color,
    val surfaceIcon: Color,
    val textDim: Color,
    val textFaint: Color,
    val searchBorder: Color,
    val cardPressedBorder: Color,
    val stickerYellow: Color,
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
        surfaceHeader = SurfaceHeader,
        surfaceChip = SurfaceChip,
        surfaceIcon = SurfaceIcon,
        textDim = TextDim,
        textFaint = TextFaint,
        searchBorder = SearchBorder,
        cardPressedBorder = CardPressedBorder,
        stickerYellow = StickerYellow,
        warning = StickerYellow,
        success = MascotOrange,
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
            surfaceHeader = SurfaceHeader,
            surfaceChip = SurfaceChip,
            surfaceIcon = SurfaceIcon,
            textDim = TextDim,
            textFaint = TextFaint,
            searchBorder = SearchBorder,
            cardPressedBorder = CardPressedBorder,
            stickerYellow = StickerYellow,
            warning = StickerYellow,
            success = MascotOrange,
            syntaxKeyword = SyntaxKeywordDark,
            syntaxString = SyntaxStringDark,
            syntaxNumber = SyntaxNumberDark,
            syntaxComment = SyntaxCommentDark,
            syntaxType = SyntaxTypeDark
        )
    } else {
        NoteSunExtraColors(
            isDark = false,
            surfaceHeader = MistHighest,
            surfaceChip = MistSurface,
            surfaceIcon = PureWhite,
            textDim = SlateMuted,
            textFaint = Color(0xFF9CA3AF),
            searchBorder = HairlineLight,
            cardPressedBorder = Color(0xFF888888),
            stickerYellow = StickerYellow,
            warning = StickerYellow,
            success = MascotOrange,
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
