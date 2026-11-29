package com.smartcanteen.app.feature.admin.riders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.feature.common.EmptyStateCard
import com.smartcanteen.app.feature.common.MetricCard
import com.smartcanteen.app.feature.common.SectionHeader
import com.smartcanteen.app.feature.common.StatusPill

@Composable
fun AdminDeliveryScreen(
    modifier: Modifier = Modifier,
    viewModel: AdminDeliveryViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var pendingAssign by remember { mutableStateOf<AdminDeliveryOrder?>(null) }
    var selectedRiderId by remember { mutableStateOf<Long?>(null) }
    var pendingDeliver by remember { mutableStateOf<AdminDeliveryOrder?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = "配送调度",
            subtitle = "演示数据 · 兜底指派待分配订单，并在送达后结算跑腿费"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(
                label = "待分配",
                value = state.pendingCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "配送中",
                value = state.assignedCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "已结算",
                value = "¥%.1f".format(state.settledAmount),
                modifier = Modifier.weight(1f)
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(DeliveryOrderFilter.entries) { filter ->
                FilterChip(
                    selected = state.filter == filter,
                    onClick = { viewModel.onFilterChange(filter) },
                    label = { Text(filter.label) }
                )
            }
        }

        if (state.orders.isEmpty()) {
            EmptyStateCard(
                title = "当前没有配送订单",
                description = "新的配送单会自动进入待分配队列"
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.orders, key = { it.id }) { order ->
                    DeliveryOrderCard(
                        order = order,
                        onAssign = {
                            selectedRiderId = null
                            pendingAssign = order
                        },
                        onDeliver = { pendingDeliver = order }
                    )
                }
            }
        }
    }

    pendingAssign?.let { order ->
        AlertDialog(
            onDismissRequest = { pendingAssign = null },
            title = { Text("指派配送员") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("为 ${order.orderNo} 选择一名在岗配送员")
                    state.riders.forEach { rider ->
                        FilterChip(
                            selected = selectedRiderId == rider.id,
                            onClick = { selectedRiderId = rider.id },
                            label = { Text(rider.name) }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedRiderId?.let { riderId ->
                            viewModel.assign(order.id, riderId)
                            pendingAssign = null
                        }
                    },
                    enabled = selectedRiderId != null
                ) {
                    Text("确认指派")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingAssign = null }) {
                    Text("取消")
                }
            }
        )
    }

    pendingDeliver?.let { order ->
        AlertDialog(
            onDismissRequest = { pendingDeliver = null },
            title = { Text("确认送达") },
            text = {
                Text(
                    "确认 ${order.orderNo} 已送达 ${order.deliveryLocation}？" +
                        "确认后 ¥%.1f 跑腿费将结算给 ${order.riderName}。".format(
                            order.deliveryFee
                        )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.markDelivered(order.id)
                        pendingDeliver = null
                    }
                ) {
                    Text("确认送达并结算")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeliver = null }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun DeliveryOrderCard(
    order: AdminDeliveryOrder,
    onAssign: () -> Unit,
    onDeliver: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.orderNo,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${order.customerName} · ${order.deliveryLocation}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = order.stage.label,
                    containerColor = when (order.stage) {
                        DeliveryOrderStage.PENDING -> Color(0xFFFFF3E0)
                        DeliveryOrderStage.ASSIGNED -> MaterialTheme.colorScheme.primaryContainer
                        DeliveryOrderStage.DELIVERED -> Color(0xFFE8F5E9)
                    },
                    contentColor = when (order.stage) {
                        DeliveryOrderStage.PENDING -> Color(0xFFAD4E00)
                        DeliveryOrderStage.ASSIGNED -> MaterialTheme.colorScheme.onPrimaryContainer
                        DeliveryOrderStage.DELIVERED -> Color(0xFF1B5E20)
                    }
                )
            }

            Text(
                text = order.itemSummary,
                style = MaterialTheme.typography.bodyLarge
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "跑腿费 ¥%.1f".format(order.deliveryFee),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                order.riderName?.let { riderName ->
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "配送员：$riderName",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.weight(1f))
                when (order.stage) {
                    DeliveryOrderStage.PENDING -> OutlinedButton(onClick = onAssign) {
                        Text("指派配送员")
                    }
                    DeliveryOrderStage.ASSIGNED -> Button(onClick = onDeliver) {
                        Text("确认送达")
                    }
                    DeliveryOrderStage.DELIVERED -> Text(
                        text = if (order.feeSettled) "已结算 ✓" else "待结算",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (order.feeSettled) {
                            Color(0xFF1B5E20)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}
