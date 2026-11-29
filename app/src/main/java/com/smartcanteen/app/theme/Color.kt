package com.smartcanteen.app.theme

import androidx.compose.ui.graphics.Color

// 三端主色：与原 Web 系统三端外观区分规范保持一致
val StudentPrimary = Color(0xFFFF5722)       // 学生端：品牌主色
val StudentPrimaryDark = Color(0xFFE64A19)   // 学生端：主色深色（按下/强调）
val MerchantPrimary = Color(0xFF1677FF)      // 商家端：蓝
val AdminPrimary = Color(0xFF722ED1)         // 管理端：紫
val RiderPrimary = Color(0xFF13A8A8)         // 校园配送端：青

// 学生端统一 UI 语义色：表单文字、分割线、状态色与浅橙背景
val CanteenTextPrimary = Color(0xFF292524)
val CanteenTextSecondary = Color(0xFF78716C)
val CanteenDivider = Color(0xFFE7DED8)
val CanteenLightOrange = Color(0xFFFFF0E8)
val CanteenSuccess = Color(0xFF16A34A)
val CanteenError = Color(0xFFDC2626)
val CanteenDisabled = Color(0xFFB8B2AE)
val CanteenCancelled = CanteenDisabled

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
    primaryContainer = CanteenLightOrange,
    primaryContainerDark = Color(0xFF5B2412),
    secondary = Color(0xFFFF8A3D),
    secondaryContainer = CanteenLightOrange,
    background = Color(0xFFFFF9F5),
    surfaceVariant = CanteenLightOrange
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
