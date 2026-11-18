package com.smartcanteen.app.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** 全局默认主题（学生端橙色） */
@Composable
fun SmartCanteenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme()
    } else {
        lightColorScheme(primary = StudentPrimary)
    }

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
fun RoleTheme(role: String, content: @Composable () -> Unit) {
    val primary = when (role) {
        "MERCHANT" -> MerchantPrimary
        "ADMIN" -> AdminPrimary
        "RIDER" -> RiderPrimary
        else -> StudentPrimary
    }
    MaterialTheme(
        colorScheme = lightColorScheme(primary = primary),
        content = content
    )
}
