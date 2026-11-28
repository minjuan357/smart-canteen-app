package com.smartcanteen.app.feature.delivery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartcanteen.app.core.model.OrderVO
import com.smartcanteen.app.core.network.UiResult
import com.smartcanteen.app.feature.common.AccentButton
import com.smartcanteen.app.feature.common.DashboardPanel
import com.smartcanteen.app.feature.common.EmptyStateCard
import com.smartcanteen.app.feature.common.GroupCard
import com.smartcanteen.app.feature.common.SectionHeader
import com.smartcanteen.app.feature.common.StatusTag
import com.smartcanteen.app.feature.common.TagTone
import com.smartcanteen.app.feature.common.ThinDivider

/** 抢单大厅：待分配的配送单，按送达地点自主接单 */
@Composable
fun RiderPendingScreen(vm: RiderViewModel, modifier: Modifier = Modifier) {
    val state by vm.pending.collectAsState()
    val busyOrderId by vm.busyOrderId.collectAsState()
    val currentState = state
    val orders = if (currentState is UiResult.Success) currentState.data.orEmpty() else emptyList()

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            title = "抢单大厅",
            subtitle = "按校内送达地点自主接单 · 跑腿费平台担保",
            trailing = { TextButton(onClick = { vm.loadPending() }) { Text("刷新") } }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DashboardPanel(
                label = "待抢单",
                value = "${orders.size} 单",
                modifier = Modifier.weight(1f)
            )
            DashboardPanel(
                label = "可结算跑腿费",
                value = "¥${String.format("%.2f", orders.sumOf { it.deliveryFee ?: 0.0 })}",
                modifier = Modifier.weight(1f),
                caption = "送达后结算"
            )
        }

        when (val s = state) {
            UiResult.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            is UiResult.Error -> RiderErrorState(s.message) { vm.loadPending() }

            is UiResult.Success -> {
                if (s.data.isNullOrEmpty()) {
                    EmptyStateCard(
                        title = "暂无待抢配送单",
                        description = "学生新下单后，这里会实时出现可抢的配送任务"
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(s.data.orEmpty()) { order ->
                            RiderOrderCard(
                                order = order,
                                actionLabel = "抢单",
                                actionEnabled = busyOrderId == null,
                                actionBusy = busyOrderId == order.id,
                                onAction = { order.id?.let(vm::grab) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 我的配送：已抢到的单，确认送达后结算跑腿费 */
@Composable
fun RiderMineScreen(vm: RiderViewModel, modifier: Modifier = Modifier) {
    val state by vm.mine.collectAsState()
    val busyOrderId by vm.busyOrderId.collectAsState()
    val currentState = state
    val orders = if (currentState is UiResult.Success) currentState.data.orEmpty() else emptyList()
    val deliveringCount = orders.count { it.deliveryStatus == 1 }
    val deliveredCount = orders.count { it.deliveryStatus == 2 }
    val income = orders.filter { it.deliveryStatus == 2 }.sumOf { it.deliveryFee ?: 0.0 }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            title = "我的配送",
            subtitle = "确认送达后，跑腿费结算到校园钱包",
            trailing = { TextButton(onClick = { vm.loadMine() }) { Text("刷新") } }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DashboardPanel("配送中", "$deliveringCount 单", Modifier.weight(1f))
            DashboardPanel("已送达", "$deliveredCount 单", Modifier.weight(1f))
            DashboardPanel("跑腿收入", "¥${String.format("%.2f", income)}", Modifier.weight(1f))
        }

        when (val s = state) {
            UiResult.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            is UiResult.Error -> RiderErrorState(s.message) { vm.loadMine() }

            is UiResult.Success -> {
                if (s.data.isNullOrEmpty()) {
                    EmptyStateCard(
                        title = "还没有接单",
                        description = "去抢单大厅接一单，开始今天的勤工助学任务"
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(s.data.orEmpty()) { order ->
                            RiderOrderCard(
                                order = order,
                                actionLabel = if (order.deliveryStatus == 1) "确认送达" else null,
                                actionEnabled = busyOrderId == null && order.deliveryStatus == 1,
                                actionBusy = busyOrderId == order.id,
                                onAction = { order.id?.let(vm::deliver) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RiderErrorState(message: String, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(message, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
            AccentButton(text = "重试", onClick = onRetry)
        }
    }
}

@Composable
internal fun RiderOrderCard(
    order: OrderVO,
    actionLabel: String?,
    actionEnabled: Boolean,
    actionBusy: Boolean,
    onAction: () -> Unit
) {
    val (statusText, tone) = when (order.deliveryStatus) {
        0 -> "待分配" to TagTone.AMBER
        1 -> "配送中" to TagTone.TEAL
        2 -> "已送达" to TagTone.GREEN
        else -> "未知状态" to TagTone.GRAY
    }
    val fee = order.deliveryFee ?: 0.0

    GroupCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "订单号 ${order.orderNo ?: "—"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            StatusTag(text = statusText, tone = tone)
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = order.stallName ?: "档口",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "送达地点：${order.deliveryLocation ?: "未填写"}",
            style = MaterialTheme.typography.bodyMedium
        )

        if (!order.pickupCode.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "取餐码：${order.pickupCode}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(12.dp))
        ThinDivider()
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "跑腿费",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "¥${String.format("%.2f", fee)}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "下单：${order.createTime ?: "—"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (actionLabel != null) {
            Spacer(Modifier.height(14.dp))
            AccentButton(
                text = actionLabel,
                onClick = onAction,
                enabled = actionEnabled,
                loading = actionBusy,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
