package com.tj.expensetracker.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.tj.expensetracker.ui.settings.ThemeMode

val LocalIsDarkTheme = staticCompositionLocalOf<Boolean?> { null }

enum class AppVisualStyle {
    CLASSIC,
    GLASS,
    CLAY
}

private val DarkChocolateColorScheme = darkColorScheme(
    primary = CopperAccent,
    onPrimary = ChocolateBgDeep,
    primaryContainer = ChocolateClayElevated,
    onPrimaryContainer = CreamTextPrimary,
    secondary = CaramelHighlight,
    onSecondary = ChocolateBgDeep,
    tertiary = SageGreen,
    background = ChocolateBgMain,
    surface = ChocolateClayBase,
    onBackground = CreamTextPrimary,
    onSurface = CreamTextPrimary,
    onSurfaceVariant = CreamTextSecondary,
    surfaceVariant = ChocolateClaySecondary,
    outline = EdgeHighlightSubtle,
    outlineVariant = ChocolateClayAccent,
    error = TerracottaRed,
    onError = ChocolateBgDeep,
    errorContainer = ChocolateClayElevated,
    onErrorContainer = TerracottaRed
)

private val DarkColorScheme = darkColorScheme(
    primary = FinanceBlueLight,
    onPrimary = Slate900,
    primaryContainer = FinanceBlueDark,
    onPrimaryContainer = Color.White,
    secondary = Slate300,
    onSecondary = Slate900,
    tertiary = IncomeGreenDark,
    background = Slate900,
    surface = Slate800,
    onBackground = Slate50,
    onSurface = Slate50,
    onSurfaceVariant = Slate400,
    surfaceVariant = Slate700,
    outline = Slate600,
    outlineVariant = Slate700,
    error = ExpenseRedDark,
    onError = Slate900,
    errorContainer = ExpenseContainerDark,
    onErrorContainer = ExpenseRedDark
)

private val LightColorScheme = lightColorScheme(
    primary = FinanceBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = FinanceBlueDark,
    secondary = Slate700,
    onSecondary = Color.White,
    tertiary = IncomeGreen,
    background = Slate50,
    surface = Color.White,
    onBackground = Slate900,
    onSurface = Slate900,
    onSurfaceVariant = Slate500,
    surfaceVariant = Slate100,
    outline = Slate200,
    outlineVariant = Slate100,
    error = ExpenseRed,
    onError = Color.White,
    errorContainer = ExpenseContainerLight,
    onErrorContainer = ExpenseRed
)

@Composable
fun ExpenseTrackerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    visualStyle: AppVisualStyle = AppVisualStyle.CLASSIC,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val darkTheme = when {
        visualStyle == AppVisualStyle.CLAY -> true
        themeMode == ThemeMode.LIGHT -> false
        themeMode == ThemeMode.DARK -> true
        else -> isSystemDark
    }

    val colorScheme = when {
        visualStyle == AppVisualStyle.CLAY -> DarkChocolateColorScheme
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val isTransparentBar = visualStyle == AppVisualStyle.GLASS || visualStyle == AppVisualStyle.CLAY
            if (isTransparentBar) {
                window.statusBarColor = Color.Transparent.toArgb()
                window.navigationBarColor = Color.Transparent.toArgb()
            } else {
                window.statusBarColor = colorScheme.background.toArgb()
                window.navigationBarColor = colorScheme.surface.toArgb()
            }
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = if (visualStyle == AppVisualStyle.CLAY) false else !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalIsDarkTheme provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
