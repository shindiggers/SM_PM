package com.example.smmoney.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.smmoney.misc.PocketMoneyThemes
import com.example.smmoney.misc.Prefs

// =========================================================================================
// SMMoney Theme Colors (Full Material 3 Specification)
// Fully future-proofed with:
// - Primary, OnPrimary, PrimaryContainer, OnPrimaryContainer
// - Secondary, OnSecondary, SecondaryContainer, OnSecondaryContainer
// - Tertiary, OnTertiary, TertiaryContainer, OnTertiaryContainer
// - Error, OnError, ErrorContainer, OnErrorContainer
// - Background, OnBackground, Surface, OnSurface, SurfaceVariant, OnSurfaceVariant
// - SurfaceContainerLowest, SurfaceContainerLow, SurfaceContainer, SurfaceContainerHigh, SurfaceContainerHighest
// - Outline, OutlineVariant
// =========================================================================================

// --- 1. Black (Dark OLED / Deep Slate) ---
val BlackColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF9ECAFF),
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF00497D),
    onPrimaryContainer = Color(0xFFD1E4FF),
    secondary = Color(0xFFBAC8DB),
    onSecondary = Color(0xFF243140),
    secondaryContainer = Color(0xFF3B4858),
    onSecondaryContainer = Color(0xFFD6E4F7),
    tertiary = Color(0xFFD4BEE6),
    onTertiary = Color(0xFF392A49),
    tertiaryContainer = Color(0xFF514061),
    onTertiaryContainer = Color(0xFFF0DBFF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF121212),
    onBackground = Color(0xFFE6E1E5),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF2B2B2B),
    onSurfaceVariant = Color(0xFFC4C7C5),
    surfaceContainerLowest = Color(0xFF0C0C0C),
    surfaceContainerLow = Color(0xFF181818),
    surfaceContainer = Color(0xFF1E1E1E),
    surfaceContainerHigh = Color(0xFF282828),
    surfaceContainerHighest = Color(0xFF333333),
    outline = Color(0xFF8E918F),
    outlineVariant = Color(0xFF444746)
)

// --- 2. White (Light Monochrome with Royal Blue Accent) ---
val WhiteColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF1B6EF3),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD9E2FF),
    onPrimaryContainer = Color(0xFF001945),
    secondary = Color(0xFF565F71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDAE2F9),
    onSecondaryContainer = Color(0xFF131C2B),
    tertiary = Color(0xFF705574),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFAD7FD),
    onTertiaryContainer = Color(0xFF28132E),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF191C1E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF191C1E),
    surfaceVariant = Color(0xFFF0F2F5),
    onSurfaceVariant = Color(0xFF44474F),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F7F7),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF2F4F7),
    surfaceContainerHighest = Color(0xFFE8EAEE),
    outline = Color(0xFF74777F),
    outlineVariant = Color(0xFFC6C6CD)
)

// --- 3. Blue (Executive Navy on Clean Cool Mist) ---
val BlueColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF1F5FA8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6E3FF),
    onPrimaryContainer = Color(0xFF001B3E),
    secondary = Color(0xFF535F70),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD7E3F8),
    onSecondaryContainer = Color(0xFF101C2B),
    tertiary = Color(0xFF6B5778),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF3DAFF),
    onTertiaryContainer = Color(0xFF251432),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF7F9FC),
    onBackground = Color(0xFF1A1C1E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFE1E8F2),
    onSurfaceVariant = Color(0xFF42474E),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F5F9),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEBF0F7),
    surfaceContainerHighest = Color(0xFFE1E8F2),
    outline = Color(0xFF72777F),
    outlineVariant = Color(0xFFC2C7CF)
)

// --- 4. Green (Forest Sage on Botanical Light) ---
val GreenColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF2B6C2B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC8EFC6),
    onPrimaryContainer = Color(0xFF002204),
    secondary = Color(0xFF52634F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5E8CF),
    onSecondaryContainer = Color(0xFF111F0F),
    tertiary = Color(0xFF386568),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBCEBEF),
    onTertiaryContainer = Color(0xFF002022),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF7F9F6),
    onBackground = Color(0xFF191C19),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF191C19),
    surfaceVariant = Color(0xFFE0E6DD),
    onSurfaceVariant = Color(0xFF424940),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F6F0),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEAF0E8),
    surfaceContainerHighest = Color(0xFFE0E6DD),
    outline = Color(0xFF72796F),
    outlineVariant = Color(0xFFC1C9BE)
)

// --- 5. Purple (Deep Plum & Orchid) ---
val PurpleColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF783A68),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD7F0),
    onPrimaryContainer = Color(0xFF33002B),
    secondary = Color(0xFF6B5865),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF4DBEC),
    onSecondaryContainer = Color(0xFF251621),
    tertiary = Color(0xFF815250),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDAD8),
    onTertiaryContainer = Color(0xFF331111),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFAF7F9),
    onBackground = Color(0xFF1E1A1D),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1E1A1D),
    surfaceVariant = Color(0xFFEEDEE7),
    onSurfaceVariant = Color(0xFF4E444B),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F0F4),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF0E7EE),
    surfaceContainerHighest = Color(0xFFEEDEE7),
    outline = Color(0xFF80747D),
    outlineVariant = Color(0xFFD0C2CC)
)

// --- 6. Coffee (Warm Roasted Espresso & Latte) ---
val CoffeeColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF7D4E1C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDCC1),
    onPrimaryContainer = Color(0xFF2C1600),
    secondary = Color(0xFF715B4C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFCDDC8),
    onSecondaryContainer = Color(0xFF28180E),
    tertiary = Color(0xFF5E6237),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE3E7B1),
    onTertiaryContainer = Color(0xFF1B1E00),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFBF8F5),
    onBackground = Color(0xFF201A15),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF201A15),
    surfaceVariant = Color(0xFFEDE1D6),
    onSurfaceVariant = Color(0xFF4F453D),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8F3EE),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF2ECE5),
    surfaceContainerHighest = Color(0xFFEDE1D6),
    outline = Color(0xFF82756B),
    outlineVariant = Color(0xFFD2C4B8)
)

// --- 7. Ruby (Crimson & Rose on Porcelain) ---
val RubyColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFFA41A3B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD9DF),
    onPrimaryContainer = Color(0xFF3F0010),
    secondary = Color(0xFF75565B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFD9DE),
    onSecondaryContainer = Color(0xFF2B1519),
    tertiary = Color(0xFF7B5733),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDCBE),
    onTertiaryContainer = Color(0xFF2C1600),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFCF8F8),
    onBackground = Color(0xFF201A1B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF201A1B),
    surfaceVariant = Color(0xFFF3DEE1),
    onSurfaceVariant = Color(0xFF524345),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF9F1F2),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF4EBEC),
    surfaceContainerHighest = Color(0xFFF3DEE1),
    outline = Color(0xFF857375),
    outlineVariant = Color(0xFFD6C2C5)
)

// --- 8. Gray (Architectural Slate) ---
val GrayColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF475D6B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCFE5F8),
    onPrimaryContainer = Color(0xFF011E2B),
    secondary = Color(0xFF585F65),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE3EB),
    onSecondaryContainer = Color(0xFF151D22),
    tertiary = Color(0xFF645B70),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEBDDF7),
    onTertiaryContainer = Color(0xFF20182A),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF8F9FA),
    onBackground = Color(0xFF1A1C1E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFE2E5E8),
    onSurfaceVariant = Color(0xFF44474A),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F4F6),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEBEDEF),
    surfaceContainerHighest = Color(0xFFE2E5E8),
    outline = Color(0xFF75787A),
    outlineVariant = Color(0xFFC5C7CA)
)

/**
 * Resolves the Material 3 ColorScheme based on the active theme name.
 */
fun getColorSchemeForTheme(themeName: String?): ColorScheme {
    return when (themeName?.trim()) {
        "Black" -> BlackColorScheme
        "Blue" -> BlueColorScheme
        "Green" -> GreenColorScheme
        "Purple" -> PurpleColorScheme
        "Coffee" -> CoffeeColorScheme
        "Ruby" -> RubyColorScheme
        "Gray" -> GrayColorScheme
        "White" -> WhiteColorScheme
        else -> BlackColorScheme // Default fallback matches PocketMoneyThemes default
    }
}

/**
 * Root theme composable for SMMoney / PocketMoney Jetpack Compose UI.
 *
 * Reads the active theme preference and applies the corresponding Material 3 color scheme,
 * making all child composables theme-aware.
 *
 * @param themeName Optional override for the theme name. Defaults to the user preference.
 * @param content The composable content to render inside the theme.
 */
@Composable
fun SMMoneyTheme(
    themeName: String = Prefs.getStringPref(Prefs.THEME_COLOR),
    content: @Composable () -> Unit
) {
    val colorScheme = getColorSchemeForTheme(themeName)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            val isDark = themeName.trim().equals("Black", ignoreCase = true) || PocketMoneyThemes.isDarkTheme()

            // For light themes (White, Blue, Green, etc.), status bar icons should be dark (isAppearanceLightStatusBars = true)
            // For dark themes (Black), status bar icons should be light (isAppearanceLightStatusBars = false)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark

            if (android.os.Build.VERSION.SDK_INT < 35) {
                @Suppress("DEPRECATION")
                window.statusBarColor = colorScheme.surface.toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = colorScheme.surface.toArgb()
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

/**
 * Universal, theme-aware financial colors for income/deposits and expenses/withdrawals/negative balances.
 * In Dark/Black themes, uses high-luminance coral red (#E57373) and pastel mint (#81C784) for optimal contrast;
 * in Light themes, uses rich crimson (#D32F2F) and forest green (#2E7D32).
 */
val ColorScheme.expenseOrNegative: Color
    get() = if (this.surface.let { 0.299 * it.red + 0.587 * it.green + 0.114 * it.blue } < 0.5) {
        Color(0xFFE57373) // Soft Coral Red from Budget summary card
    } else {
        Color(0xFFD32F2F) // Deep Crimson
    }

val ColorScheme.incomeOrPositive: Color
    get() = if (this.surface.let { 0.299 * it.red + 0.587 * it.green + 0.114 * it.blue } < 0.5) {
        Color(0xFF81C784) // Pastel Mint Green
    } else {
        Color(0xFF2E7D32) // Forest Green
    }

