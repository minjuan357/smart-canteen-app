package com.smartcanteen.app.feature.student.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.smartcanteen.app.theme.CanteenCancelled
import com.smartcanteen.app.theme.CanteenDivider
import com.smartcanteen.app.theme.CanteenError
import com.smartcanteen.app.theme.CanteenLightOrange
import com.smartcanteen.app.theme.CanteenSuccess
import com.smartcanteen.app.theme.CanteenTextSecondary
import com.smartcanteen.app.theme.StudentPrimary
import com.smartcanteen.app.theme.StudentPrimaryDark

/** 统一金额显示，避免各页面出现 12 / 12.0 / 12.00 混用。 */
fun formatMoney(value: Double?): String = String.format(java.util.Locale.US, "%.2f", value ?: 0.0)

/**
 * 把后端 LocalDateTime 字符串转成易读格式：
 * 2026-11-27T16:00:42 -> 2026-11-27 16:00
 * 不解析业务语义，仅仅是展示格式化。
 */
fun formatTime(raw: Any?): String {
    if (raw == null) return "—"
    // Spring Boot 默认可能把 LocalDateTime 序列化成 [年,月,日,时,分,秒]，这里兼容两种格式。
    val text = when (raw) {
        is String -> raw.trim()
        is List<*> -> {
            val part = raw.map { it.toString() }
            return if (part.size >= 5) {
                "${part[0]}-${part[1].padStart(2, '0')}-${part[2].padStart(2, '0')} " +
                    "${part[3].padStart(2, '0')}:${part[4].padStart(2, '0')}"
            } else {
                part.joinToString("-")
            }
        }
        else -> raw.toString().trim()
    }
    if (text.isBlank()) return "—"
    val separatorIndex = text.indexOfFirst { it == 'T' || it == ' ' || it == 't' }
    if (separatorIndex <= 0 || separatorIndex >= text.length - 1) return text
    val date = text.substring(0, separatorIndex)
    val time = text.substring(separatorIndex + 1)
        .substringBefore('.')
        .substringBefore('+')
        .take(5)
    return if (time.length == 5) "$date $time" else text
}

fun orderStatusText(status: Int?): String = when (status) {
    0 -> "待处理"
    1 -> "已完成"
    2 -> "已取消"
    else -> "未知状态"
}

/**
 * 学生端统一菜品图片组件。
 * - 有后端 image URL：按该菜品自己的地址加载，失败时回退到稳定占位图。
 * - 无 URL：显示按 dishId 稳定生成的临时占位，不是真实菜品照片。
 *   同一菜品在首页/菜单/购物车/订单中会保持同一视觉，不会按位置随机分配。
 */
@Composable
fun DishImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    dishId: Long? = null,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (imageUrl.isNullOrBlank()) {
        Box(modifier, contentAlignment = Alignment.Center) {
            DishPlaceholder(dishId = dishId, name = contentDescription)
        }
    } else {
        // Coil 2.x 的 AsyncImage 没有 composable placeholder 参数：
        // 把稳定占位图放在底层，图片加载成功时自然覆盖；失败/加载中时占位图仍可见。
        Box(modifier) {
            DishPlaceholder(dishId = dishId, name = contentDescription)
            AsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/** 临时占位素材：后端补齐 image 字段后会自动被真实图片替代。 */
@Composable
private fun DishPlaceholder(dishId: Long?, name: String?) {
    val colors = listOf(
        Color(0xFFFFF0E6),
        Color(0xFFFFE7DB),
        Color(0xFFFFF7E6),
        Color(0xFFEAF6EE),
        Color(0xFFFCEBF3),
        Color(0xFFE9F2FF)
    )
    val index = (((dishId ?: 0L) and 0x7fffffff) % colors.size).toInt()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors[index]),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
    ) {
        Icon(
            imageVector = Icons.Filled.Restaurant,
            contentDescription = null,
            tint = StudentPrimary,
            modifier = Modifier.size(28.dp)
        )
        if (!name.isNullOrBlank()) {
            Text(
                text = name.take(1),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = StudentPrimary,
                maxLines = 1
            )
        }
    }
}

/** 学生端统一顶部栏。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "返回")
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.primary
        )
    )
}

/** 模块标题，统一标题层级。 */
@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CanteenTextSecondary
                )
            }
        }
        if (action != null) {
            Spacer(Modifier.width(8.dp))
            action()
        }
    }
}

/** 统一胶囊分类标签，保留多选逻辑，只替换视觉。 */
@Composable
fun CapsuleChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) StudentPrimary else Color.White,
        contentColor = if (selected) Color.White else CanteenTextSecondary,
        border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, CanteenDivider)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** 订单状态标签：待处理橙、已完成绿、已取消灰。 */
@Composable
fun OrderStatusTag(status: Int?, modifier: Modifier = Modifier) {
    val label = orderStatusText(status)
    val container = when (status) {
        0 -> CanteenLightOrange
        1 -> Color(0xFFE8F7EE)
        2 -> Color(0xFFF3F4F6)
        else -> CanteenDivider
    }
    val content = when (status) {
        0 -> StudentPrimary
        1 -> CanteenSuccess
        2 -> CanteenCancelled
        else -> CanteenTextSecondary
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = container,
        contentColor = content
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun StudentLoading(
    modifier: Modifier = Modifier,
    message: String = "加载中..."
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(color = StudentPrimary)
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = CanteenTextSecondary
            )
        }
    }
}

@Composable
fun StudentError(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = CanteenError,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = StudentPrimaryDark)
            ) { Text("重试") }
        }
    }
}

/** 统一二次确认弹窗：删除商品、取消订单等破坏性操作复用。 */
@Composable
fun StudentConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmText: String = "确定",
    destructive: Boolean = true
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = if (destructive) {
                    ButtonDefaults.textButtonColors(contentColor = CanteenError)
                } else {
                    ButtonDefaults.textButtonColors(contentColor = StudentPrimaryDark)
                }
            ) { Text(confirmText) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

/** 空数据状态，图标统一使用 Material Icons，不再用 Emoji。 */
@Composable
fun StudentEmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String? = null,
    action: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = CanteenLightOrange,
                contentColor = StudentPrimary
            ) {
                Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp))
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (!description.isNullOrBlank()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = CanteenTextSecondary,
                    textAlign = TextAlign.Center
                )
            }
            action?.invoke()
        }
    }
}

/** 列表信息行：左标签右内容，长内容可省略，避免订单号溢出。 */
@Composable
fun InfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = Color.Unspecified,
    valueWeight: FontWeight = FontWeight.Medium
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = CanteenTextSecondary,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = valueColor,
            fontWeight = valueWeight,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.4f)
        )
    }
}

/** 卡片统一圆角与浅边框视觉。 */
@Composable
fun StudentCard(
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val border = androidx.compose.foundation.BorderStroke(1.dp, CanteenDivider)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = Color.White,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = border,
            shadowElevation = 2.dp
        ) {
            Column(content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = Color.White,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = border,
            shadowElevation = 2.dp
        ) {
            Column(content = content)
        }
    }
}
