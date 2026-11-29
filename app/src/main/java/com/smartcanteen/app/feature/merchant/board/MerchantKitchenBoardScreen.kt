package com.smartcanteen.app.feature.merchant.board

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
fun MerchantKitchenBoardScreen(
    modifier: Modifier = Modifier,
    viewModel: MerchantKitchenViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = "出餐看板",
            subtitle = "演示数据 · 出餐后进入待取餐，学生到店后完成核销"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                label = "待出餐",
                value = state.preparingCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "待取餐",
                value = state.readyCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "已完成",
                value = state.completedCount.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KitchenOrderFilter.entries.forEach { filter ->
                FilterChip(
                    selected = state.filter == filter,
                    onClick = { viewModel.onFilterChange(filter) },
                    label = { Text(filter.label) }
                )
            }
        }

        if (state.orders.isEmpty()) {
            EmptyStateCard(
                title = "当前没有需要处理的订单",
                description = "新的自取订单会自动进入待出餐队列"
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.orders, key = { it.id }) { order ->
                    KitchenOrderCard(
                        order = order,
                        onMarkReady = { viewModel.markReady(order.id) },
                        onVerify = { viewModel.verifyPickup(order.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun KitchenOrderCard(
    order: KitchenOrder,
    onMarkReady: () -> Unit,
    onVerify: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.orderNo,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${order.customerName} · ${order.createdAt}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = order.stage.label,
                    containerColor = when (order.stage) {
                        KitchenOrderStage.PREPARING -> Color(0xFFFFF3E0)
                        KitchenOrderStage.READY -> MaterialTheme.colorScheme.primaryContainer
                        KitchenOrderStage.COMPLETED -> Color(0xFFE8F5E9)
                    },
                    contentColor = when (order.stage) {
                        KitchenOrderStage.PREPARING -> Color(0xFFAD4E00)
                        KitchenOrderStage.READY -> MaterialTheme.colorScheme.onPrimaryContainer
                        KitchenOrderStage.COMPLETED -> Color(0xFF1B5E20)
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
                Column {
                    Text(
                        text = "取餐码",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = order.pickupCode,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "¥%.1f".format(order.amount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(12.dp))
                when (order.stage) {
                    KitchenOrderStage.PREPARING -> Button(onClick = onMarkReady) {
                        Text("标记出餐")
                    }
                    KitchenOrderStage.READY -> Button(onClick = onVerify) {
                        Text("核销取餐")
                    }
                    KitchenOrderStage.COMPLETED -> Text(
                        text = "已完成",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
