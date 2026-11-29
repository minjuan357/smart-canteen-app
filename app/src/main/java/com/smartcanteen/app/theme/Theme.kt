package com.smartcanteen.app.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.smartcanteen.app.theme.CanteenDivider
import com.smartcanteen.app.theme.CanteenError
import com.smartcanteen.app.theme.CanteenLightOrange
import com.smartcanteen.app.theme.CanteenTextPrimary
import com.smartcanteen.app.theme.CanteenTextSecondary

/** 全局默认主题（学生端橙色） */
@Composable
fun SmartCanteenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = roleColorScheme("STUDENT", darkTheme)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(colorScheme = colorScheme, content = content)
}

/** 按角色切换主题色（结算/主界面按角色注入） */
@Composable
fun RoleTheme(
    role: String,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = roleColorScheme(role, darkTheme),
        content = content
    )
}

private fun roleColorScheme(role: String, darkTheme: Boolean): ColorScheme {
    val palette = rolePalette(role)
    return if (darkTheme) {
        darkColorScheme(
            primary = palette.primaryDark,
            onPrimary = Color(0xFF1B1B1F),
            primaryContainer = palette.primaryContainerDark,
            onPrimaryContainer = Color.White,
            secondary = palette.primaryDark,
            secondaryContainer = palette.primaryContainerDark,
            background = Color(0xFF121316),
            surface = Color(0xFF1B1C20),
            surfaceVariant = Color(0xFF282A30)
        )
    } else {
        val scheme = lightColorScheme(
            primary = palette.primary,
            onPrimary = Color.White,
            primaryContainer = palette.primaryContainer,
            onPrimaryContainer = palette.primary,
            secondary = palette.secondary,
            secondaryContainer = palette.secondaryContainer,
            background = palette.background,
            surface = Color.White,
            surfaceVariant = palette.surfaceVariant
        )
        if (role.equals("STUDENT", ignoreCase = true)) {
            scheme.copy(
                onSurface = CanteenTextPrimary,
                onSurfaceVariant = CanteenTextSecondary,
                outlineVariant = CanteenDivider,
                surfaceVariant = CanteenLightOrange,
                error = CanteenError
            )
        } else {
            scheme
        }
    }
}
