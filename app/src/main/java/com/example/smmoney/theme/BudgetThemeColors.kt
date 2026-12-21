package com.example.smmoney.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.smmoney.misc.Prefs

@Immutable
data class BudgetPillColors(
    val textColor: Color,
    val containerColor: Color,
    val borderColor: Color
) {
    val border: BorderStroke get() = BorderStroke(1.dp, borderColor)
}

@Immutable
data class BudgetStatusColors(
    val aheadPill: BudgetPillColors,
    val behindPill: BudgetPillColors,
    val barAheadColor: Color,
    val barBehindColor: Color
)

/**
 * Returns dynamic, theme-aware colors for "Ahead" and "Behind" budget variance lozenges/pills
 * and progress bar fills.
 *
 * Employs luminance and saturation separation so that progress bars are instantly "glanceable"
 * across every theme (Green, Purple, Blue, Coffee, Gray, Black, White, Ruby).
 */
@Composable
fun getBudgetStatusColors(): BudgetStatusColors {
    val activeTheme = Prefs.getStringPref(Prefs.THEME_COLOR).trim().ifEmpty { "Black" }

    return when (activeTheme) {
        "Black" -> BudgetStatusColors(
            aheadPill = BudgetPillColors(
                textColor = Color(0xFF81C784),          // Pastel Mint Green
                containerColor = Color(0xFF1B3B22),      // Deep Forest Tint
                borderColor = Color(0xFF81C784).copy(alpha = 0.50f)
            ),
            behindPill = BudgetPillColors(
                textColor = Color(0xFFE57373),          // Soft Coral / Rose Red
                containerColor = Color(0xFF3B1E22),      // Deep Wine Tint
                borderColor = Color(0xFFE57373).copy(alpha = 0.50f)
            ),
            barAheadColor = Color(0xFF4CAF50),           // Vivid Lime-Mint
            barBehindColor = Color(0xFFEF5350)           // Bright Coral Red
        )

        "White" -> BudgetStatusColors(
            aheadPill = BudgetPillColors(
                textColor = Color(0xFF1B5E20),
                containerColor = Color(0xFFE8F5E9),
                borderColor = Color(0xFF1B5E20).copy(alpha = 0.40f)
            ),
            behindPill = BudgetPillColors(
                textColor = Color(0xFFB71C1C),
                containerColor = Color(0xFFFFEBEE),
                borderColor = Color(0xFFB71C1C).copy(alpha = 0.40f)
            ),
            barAheadColor = Color(0xFF00C853),           // Electric Emerald
            barBehindColor = Color(0xFFFF1744)           // Electric Scarlet
        )

        "Blue" -> BudgetStatusColors(
            // Blue theme primary is dark navy (#1F5FA8).
            // Ahead: High-luminance vivid Kelly green (#00C853) that jumps out against navy
            aheadPill = BudgetPillColors(
                textColor = Color(0xFF0D532B),
                containerColor = Color(0xFFE2F4E7),
                borderColor = Color(0xFF2E7D32).copy(alpha = 0.45f)
            ),
            behindPill = BudgetPillColors(
                textColor = Color(0xFFB71C1C),
                containerColor = Color(0xFFFFEBEE),
                borderColor = Color(0xFFB71C1C).copy(alpha = 0.40f)
            ),
            barAheadColor = Color(0xFF00C853),           // High-luminance Kelly Green (pops against navy)
            barBehindColor = Color(0xFFFF1744)           // High-luminance Crimson Red
        )

        "Green" -> BudgetStatusColors(
            // Green theme primary is deep sage/forest (#2B6C2B).
            // Ahead: Neon/Electric Mint (#00E676) provides massive luminance contrast against dark sage!
            aheadPill = BudgetPillColors(
                textColor = Color(0xFF004D40),
                containerColor = Color(0xFFE0F2F1),
                borderColor = Color(0xFF00796B).copy(alpha = 0.50f)
            ),
            // Behind: Blazing Fiery Orange-Red (#FF3D00) provides stark complementary pop
            behindPill = BudgetPillColors(
                textColor = Color(0xFFBF360C),
                containerColor = Color(0xFFFBE9E7),
                borderColor = Color(0xFFD84315).copy(alpha = 0.50f)
            ),
            barAheadColor = Color(0xFF00E676),           // High-luminance Electric Mint (stark light vs dark)
            barBehindColor = Color(0xFFFF3D00)           // Blazing Fiery Orange-Red
        )

        "Purple" -> BudgetStatusColors(
            // Purple theme primary is plum (#783A68).
            // Ahead: Electric Emerald (#00C853)
            aheadPill = BudgetPillColors(
                textColor = Color(0xFF1B5E20),
                containerColor = Color(0xFFE8F5E9),
                borderColor = Color(0xFF2E7D32).copy(alpha = 0.45f)
            ),
            // Behind: Hot Amber/Orange-Red (#FF5722) that completely escapes the purple/magenta spectrum
            behindPill = BudgetPillColors(
                textColor = Color(0xFFBF360C),
                containerColor = Color(0xFFFBE9E7),
                borderColor = Color(0xFFD84315).copy(alpha = 0.50f)
            ),
            barAheadColor = Color(0xFF00C853),           // Electric Emerald
            barBehindColor = Color(0xFFFF5722)           // Hot Amber-Red (escapes purple/magenta spectrum)
        )

        "Coffee" -> BudgetStatusColors(
            // Coffee theme primary is warm roasted brown (#7D4E1C).
            aheadPill = BudgetPillColors(
                textColor = Color(0xFF1B5E20),
                containerColor = Color(0xFFE8F5E9),
                borderColor = Color(0xFF1B5E20).copy(alpha = 0.40f)
            ),
            behindPill = BudgetPillColors(
                textColor = Color(0xFFB71C1C),
                containerColor = Color(0xFFFFEBEE),
                borderColor = Color(0xFFB71C1C).copy(alpha = 0.40f)
            ),
            barAheadColor = Color(0xFF00C853),           // Electric Emerald
            barBehindColor = Color(0xFFFF1744)           // Vivid Scarlet
        )

        "Ruby" -> BudgetStatusColors(
            // Ruby theme primary is wine/crimson (#A41A3B).
            aheadPill = BudgetPillColors(
                textColor = Color(0xFF1B5E20),
                containerColor = Color(0xFFE8F5E9),
                borderColor = Color(0xFF1B5E20).copy(alpha = 0.40f)
            ),
            // Behind: Blazing Flame Orange (#FF3D00) distinct from wine/ruby
            behindPill = BudgetPillColors(
                textColor = Color(0xFFBF360C),
                containerColor = Color(0xFFFBE9E7),
                borderColor = Color(0xFFD84315).copy(alpha = 0.45f)
            ),
            barAheadColor = Color(0xFF00C853),           // Electric Emerald
            barBehindColor = Color(0xFFFF3D00)           // Flame Orange (pops from wine)
        )

        "Gray" -> BudgetStatusColors(
            // Gray theme primary is architectural slate (#475D6B).
            aheadPill = BudgetPillColors(
                textColor = Color(0xFF1B5E20),
                containerColor = Color(0xFFE8F5E9),
                borderColor = Color(0xFF1B5E20).copy(alpha = 0.35f)
            ),
            behindPill = BudgetPillColors(
                textColor = Color(0xFFB71C1C),
                containerColor = Color(0xFFFFEBEE),
                borderColor = Color(0xFFB71C1C).copy(alpha = 0.35f)
            ),
            barAheadColor = Color(0xFF00C853),           // Electric Emerald
            barBehindColor = Color(0xFFFF1744)           // Electric Scarlet
        )

        else -> BudgetStatusColors(
            aheadPill = BudgetPillColors(
                textColor = Color(0xFF1B5E20),
                containerColor = Color(0xFFE8F5E9),
                borderColor = Color(0xFF1B5E20).copy(alpha = 0.35f)
            ),
            behindPill = BudgetPillColors(
                textColor = Color(0xFFB71C1C),
                containerColor = Color(0xFFFFEBEE),
                borderColor = Color(0xFFB71C1C).copy(alpha = 0.35f)
            ),
            barAheadColor = Color(0xFF00C853),
            barBehindColor = Color(0xFFFF1744)
        )
    }
}
