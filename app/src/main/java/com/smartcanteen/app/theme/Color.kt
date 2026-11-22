package com.smartcanteen.app.theme

import androidx.compose.ui.graphics.Color

// 三端主色：与原 Web 系统三端外观区分规范保持一致
val StudentPrimary = Color(0xFFFA541C)   // 学生端：暖橙
val MerchantPrimary = Color(0xFF1677FF)  // 商家端：蓝
val AdminPrimary = Color(0xFF722ED1)     // 管理端：紫
val RiderPrimary = Color(0xFF13A8A8)     // 校园配送端：青

/**
 * 每端的完整品牌色，而不只是一个 primary。
 * 这样明暗主题、容器色、背景色和强调色都能保持同一套角色语义。
 */
internal data class RolePalette(
    val primary: Color,
    val primaryDark: Color,
    val primaryContainer: Color,
    val primaryContainerDark: Color,
    val secondary: Color,
    val secondaryContainer: Color,
    val background: Color,
    val surfaceVariant: Color
)

internal val StudentPalette = RolePalette(
    primary = StudentPrimary,
    primaryDark = Color(0xFFFFB08A),
    primaryContainer = Color(0xFFFFE7DB),
    primaryContainerDark = Color(0xFF5B2412),
    secondary = Color(0xFFFF8A3D),
    secondaryContainer = Color(0xFFFFF0E6),
    background = Color(0xFFFFF9F5),
    surfaceVariant = Color(0xFFFFEDE4)
)

internal val MerchantPalette = RolePalette(
    primary = MerchantPrimary,
    primaryDark = Color(0xFF91CAFF),
    primaryContainer = Color(0xFFE6F4FF),
    primaryContainerDark = Color(0xFF102A4C),
    secondary = Color(0xFF13C2C2),
    secondaryContainer = Color(0xFFE6FFFB),
    background = Color(0xFFF5F9FF),
    surfaceVariant = Color(0xFFEAF4FF)
)

internal val AdminPalette = RolePalette(
    primary = AdminPrimary,
    primaryDark = Color(0xFFC7A0FF),
    primaryContainer = Color(0xFFF3E8FF),
    primaryContainerDark = Color(0xFF2F174D),
    secondary = Color(0xFFB37FEB),
    secondaryContainer = Color(0xFFF9F0FF),
    background = Color(0xFFFBF8FF),
    surfaceVariant = Color(0xFFF3E8FF)
)

internal val RiderPalette = RolePalette(
    primary = RiderPrimary,
    primaryDark = Color(0xFF5CDBD3),
    primaryContainer = Color(0xFFE6FFFB),
    primaryContainerDark = Color(0xFF103C3A),
    secondary = Color(0xFF36CFC9),
    secondaryContainer = Color(0xFFE6FFFB),
    background = Color(0xFFF4FCFB),
    surfaceVariant = Color(0xFFE6FFFB)
)

internal fun rolePalette(role: String): RolePalette = when (role.uppercase()) {
    "MERCHANT" -> MerchantPalette
    "ADMIN" -> AdminPalette
    "RIDER" -> RiderPalette
    else -> StudentPalette
}
