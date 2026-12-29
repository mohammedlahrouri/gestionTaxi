package com.moham.taxi.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
fun GestionTaxiTheme(
    appTheme: String = "blue",
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val extendedColors = remember(appTheme) {
        if (appTheme == "green") {
            TaxiExtendedColors(
                brandButton = BrandGreenButton,
                onBrandButton = Color.White,
                expenseButton = AccentRed,
                onExpenseButton = Color.White,
                incomeForeground = PrimaryGreenDarkFg,
                expenseForeground = ErrorDarkFg,
                warningForeground = WarningDarkFg,
                surfaceElevated = Color(0xFF252528),
                borderSubtle = OutlineVariantDark,
                textMuted = TextMutedDark
            )
        } else {
            TaxiExtendedColors(
                brandButton = BrandBlueButton,
                onBrandButton = Color.White,
                expenseButton = AccentRed,
                onExpenseButton = Color.White,
                incomeForeground = PrimaryGreenDarkFg,
                expenseForeground = ErrorDarkFg,
                warningForeground = WarningDarkFg,
                surfaceElevated = Color(0xFF252528),
                borderSubtle = OutlineVariantDark,
                textMuted = TextMutedDark
            )
        }
    }

    val darkColorScheme = remember(appTheme) {
        when (appTheme) {
            "green" -> darkColorScheme(
                primary = PrimaryGreenDarkFg,
                onPrimary = Color(0xFF05240A),
                primaryContainer = Color(0xFF1B5E20),
                onPrimaryContainer = Color(0xFFE8F5E9),
                secondary = Color(0xFF81C784),
                onSecondary = Color(0xFF05240A),
                secondaryContainer = Color(0xFF1D3A22),
                onSecondaryContainer = Color(0xFFD7F2DA),
                tertiary = PrimaryBlueDarkFg,
                onTertiary = Color(0xFF061E38),
                tertiaryContainer = Color(0xFF153B66),
                onTertiaryContainer = Color(0xFFD8ECFF),
                background = DarkBackground,
                onBackground = Color(0xFFF5F7FA),
                surface = DarkSurface,
                onSurface = Color(0xFFF5F7FA),
                surfaceVariant = DarkCard,
                onSurfaceVariant = TextMutedDark,
                surfaceContainerLowest = Color(0xFF0D0D0D),
                surfaceContainerLow = Color(0xFF181818),
                surfaceContainer = DarkSurface,
                surfaceContainerHigh = Color(0xFF252525),
                surfaceContainerHighest = Color(0xFF2E2E2E),
                outline = OutlineDark,
                outlineVariant = OutlineVariantDark,
                error = ErrorDarkFg,
                onError = Color(0xFF3B0907),
                errorContainer = Color(0xFF5C1A1B),
                onErrorContainer = Color(0xFFFFDAD6)
            )

            else -> darkColorScheme( // "blue"
                primary = PrimaryBlueDarkFg,
                onPrimary = Color(0xFF061E38),
                primaryContainer = Color(0xFF154A8A),
                onPrimaryContainer = Color(0xFFE3F2FD),
                secondary = Color(0xFF90CAF9),
                onSecondary = Color(0xFF061E38),
                secondaryContainer = Color(0xFF1E324A),
                onSecondaryContainer = Color(0xFFD6E6FA),
                tertiary = PrimaryGreenDarkFg,
                onTertiary = Color(0xFF05240A),
                tertiaryContainer = Color(0xFF1B4324),
                onTertiaryContainer = Color(0xFFD8F5DD),
                background = DarkBackground,
                onBackground = Color(0xFFF5F7FA),
                surface = DarkSurface,
                onSurface = Color(0xFFF5F7FA),
                surfaceVariant = DarkCard,
                onSurfaceVariant = TextMutedDark,
                surfaceContainerLowest = Color(0xFF0D0D0D),
                surfaceContainerLow = Color(0xFF181818),
                surfaceContainer = DarkSurface,
                surfaceContainerHigh = Color(0xFF252525),
                surfaceContainerHighest = Color(0xFF2E2E2E),
                outline = OutlineDark,
                outlineVariant = OutlineVariantDark,
                error = ErrorDarkFg,
                onError = Color(0xFF3B0907),
                errorContainer = Color(0xFF5C1A1B),
                onErrorContainer = Color(0xFFFFDAD6)
            )
        }
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            dynamicDarkColorScheme(context)
        }
        else -> darkColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
        }
    }

    CompositionLocalProvider(LocalTaxiColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
