package com.smartcanteen.app.feature.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** 全 App 统一设计基调：极浅灰底 + 纯白卡片 + 细分割线 + 饱满圆角按钮。 */
object AppStyle {
    val CanvasBackground = Color(0xFFF7F8FA)
    val Divider = Color(0xFFEEEEEE)
    val CardShape = RoundedCornerShape(18.dp)
    val PillShape = RoundedCornerShape(50)
    val CardElevation = 2.dp
}

/** 浅灰页面底：给 Scaffold / Column 套上即可统一背景。 */
fun Modifier.appBackground(): Modifier = this.background(AppStyle.CanvasBackground)

/**
 * 渐变数据看板：顶部两块指标共用，主色由当前角色主题提供。
 * value 用大号粗体强调，caption 用浅色小字。
 */
@Composable
fun DashboardPanel(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    caption: String? = null,
    icon: (@Composable () -> Unit)? = null
) {
    val primary = MaterialTheme.colorScheme.primary
    val brush = Brush.linearGradient(
        listOf(primary.copy(alpha = 0.92f), primary.copy(alpha = 0.62f))
    )
    Surface(
        modifier = modifier.shadow(AppStyle.CardElevation, AppStyle.CardShape),
        shape = AppStyle.CardShape,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) { icon() }
                    Spacer(Modifier.width(10.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = value,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1
                    )
                    if (caption != null) {
                        Text(
                            text = caption,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

/** 状态标签：浅色底 + 加深文字，替代生硬的纯色胶囊。 */
enum class TagTone { AMBER, TEAL, GREEN, GRAY, PRIMARY }

@Composable
fun StatusTag(
    text: String,
    tone: TagTone = TagTone.PRIMARY,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val (bg, fg) = when (tone) {
        TagTone.AMBER -> Color(0xFFFFF3E0) to Color(0xFFB35C00)
        TagTone.TEAL -> Color(0xFFE0F7F4) to Color(0xFF0E7C74)
        TagTone.GREEN -> Color(0xFFE8F6EC) to Color(0xFF237A3D)
        TagTone.GRAY -> Color(0xFFF0F1F3) to Color(0xFF7A7F87)
        TagTone.PRIMARY -> primary.copy(alpha = 0.12f) to primary
    }
    Surface(
        modifier = modifier,
        shape = AppStyle.PillShape,
        color = bg
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = fg
        )
    }
}

/**
 * 主操作按钮：渐变填充 + 微阴影 + 顶部高光，替代扁平默认按钮。
 * enabled=false 时自动降级为灰色，避免重复点击误操作。
 */
@Composable
fun AccentButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    val primary = MaterialTheme.colorScheme.primary
    val brush = if (enabled) {
        Brush.linearGradient(
            listOf(primary.copy(alpha = 0.78f), primary, primary.copy(alpha = 0.88f))
        )
    } else {
        Brush.linearGradient(listOf(AppStyle.Divider, AppStyle.Divider))
    }
    val fg = if (enabled) Color.White else Color(0xFFA8ACB3)
    Box(
        modifier = modifier
            .shadow(if (enabled) 6.dp else 0.dp, AppStyle.PillShape)
            .clip(AppStyle.PillShape)
            .background(brush)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (loading) "处理中..." else text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            textAlign = TextAlign.Center
        )
    }
}

/** 白底分组卡片：列表项之间用 1px 浅灰分割线。 */
@Composable
fun GroupCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.shadow(AppStyle.CardElevation, AppStyle.CardShape),
        shape = AppStyle.CardShape,
        color = Color.White
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
fun ThinDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(AppStyle.Divider)
    )
}

/**
 * 空状态插画：用 Canvas 画一只简约小铃铛，灰色调，不依赖任何图片资源。
 * 替换原来那条突兀的绿色短横线。
 */
@Composable
fun EmptyBellArt(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFFC9CED6)
) {
    Canvas(modifier = modifier.size(88.dp)) {
        drawCircle(color = tint.copy(alpha = 0.12f), radius = size.minDimension * 0.46f)
        drawBell(this, tint)
    }
}

private fun drawBell(scope: DrawScope, color: Color) {
    scope.apply {
        val w = size.width
        val h = size.height
        val bellTop = h * 0.30f
        val bellBottom = h * 0.66f
        // 铃身：用一条闭合路径画出圆顶 + 微喇下沿
        val path = Path().apply {
            moveTo(w * 0.34f, bellBottom)
            lineTo(w * 0.38f, bellTop + h * 0.05f)
            cubicTo(
                w * 0.39f, bellTop - h * 0.03f,
                w * 0.61f, bellTop - h * 0.03f,
                w * 0.62f, bellTop + h * 0.05f
            )
            lineTo(w * 0.66f, bellBottom)
            close()
        }
        drawPath(path, color = color)
        drawLine(color, Offset(w * 0.30f, bellBottom), Offset(w * 0.70f, bellBottom), strokeWidth = 5.dp.toPx())
        drawCircle(color, radius = 4.dp.toPx(), center = Offset(w * 0.5f, h * 0.73f))
        // 顶部小环
        drawCircle(
            color = color,
            radius = 6.dp.toPx(),
            center = Offset(w * 0.5f, bellTop - h * 0.02f),
            style = Stroke(width = 3.dp.toPx())
        )
    }
}

/**
 * 渐变头部：头像 + 昵称 + 副标题，文字反白。
 * 学生端传橙色、骑手端传青色（由调用方 RoleTheme 决定 primary）。
 */
@Composable
fun ProfileHero(
    avatarText: String,
    name: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val primary = MaterialTheme.colorScheme.primary
    val brush = Brush.linearGradient(
        listOf(primary.copy(alpha = 0.95f), primary.copy(alpha = 0.68f))
    )
    Surface(
        modifier = modifier.shadow(AppStyle.CardElevation, AppStyle.CardShape),
        shape = AppStyle.CardShape,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush)
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = avatarText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = primary
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
            trailing?.invoke()
        }
    }
}

/** 登录页顶部插画：一碗冒热气的饭 + 食堂托盘，纯 Canvas 绘制。 */
@Composable
fun CanteenLogoArt(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier.size(120.dp)) {
        val w = size.width
        val h = size.height
        // 背景圆
        drawCircle(color = primary.copy(alpha = 0.10f), radius = size.minDimension * 0.48f)
        // 托盘
        drawRoundRect(
            color = primary.copy(alpha = 0.25f),
            topLeft = Offset(w * 0.18f, h * 0.72f),
            size = Size(w * 0.64f, h * 0.10f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx())
        )
        // 碗：半圆 + 底座
        drawArc(
            color = primary,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.26f, h * 0.46f),
            size = Size(w * 0.48f, h * 0.30f)
        )
        drawRoundRect(
            color = primary.copy(alpha = 0.75f),
            topLeft = Offset(w * 0.40f, h * 0.74f),
            size = Size(w * 0.20f, h * 0.04f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
        )
        // 三缕热气
        val steamColor = primary.copy(alpha = 0.55f)
        for (i in 0..2) {
            val x = w * (0.40f + i * 0.10f)
            drawLine(
                color = steamColor,
                start = Offset(x, h * 0.42f),
                end = Offset(x + w * 0.02f, h * 0.30f),
                strokeWidth = 3.dp.toPx()
            )
        }
    }
}
