package com.smartcanteen.app.feature.merchant.dish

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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
fun MerchantDishScreen(
    modifier: Modifier = Modifier,
    viewModel: MerchantDishViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = "菜品管理",
            subtitle = "当前为演示数据，后端接入后保持相同交互"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                label = "全部菜品",
                value = state.totalCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "出售中",
                value = state.onShelfCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "低库存",
                value = state.lowStockCount.toString(),
                modifier = Modifier.weight(1f),
                caption = "1–10 份"
            )
        }

        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("搜索菜名或分类") }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MerchantDishFilter.entries.forEach { filter ->
                FilterChip(
                    selected = state.filter == filter,
                    onClick = { viewModel.onFilterChange(filter) },
                    label = { Text(filter.label) }
                )
            }
        }

        if (state.dishes.isEmpty()) {
            EmptyStateCard(
                title = "没有匹配的菜品",
                description = "尝试修改搜索关键词或切换筛选条件"
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.dishes, key = { it.id }) { dish ->
                    MerchantDishCard(
                        dish = dish,
                        onShelfChange = { viewModel.setOnShelf(dish.id, it) },
                        onStockChange = { delta ->
                            viewModel.changeStock(dish.id, dish.dailyStock, delta)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MerchantDishCard(
    dish: MerchantDish,
    onShelfChange: (Boolean) -> Unit,
    onStockChange: (Int) -> Unit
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
                        text = dish.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${dish.category} · 已售 ${dish.soldCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = if (dish.isOnShelf) "出售中" else "已下架",
                    containerColor = if (dish.isOnShelf) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    contentColor = if (dish.isOnShelf) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "¥%.1f".format(dish.price),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = if (dish.dailyStock <= 10) "库存紧张" else "每日限量",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (dish.dailyStock <= 10) {
                        Color(0xFFD46B08)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Spacer(Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { onStockChange(-1) },
                    enabled = dish.dailyStock > 0,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("−")
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = dish.dailyStock.toString(),
                    modifier = Modifier.width(34.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(4.dp))
                OutlinedButton(
                    onClick = { onStockChange(1) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("+")
                }
                Spacer(Modifier.width(10.dp))
                Switch(
                    checked = dish.isOnShelf,
                    onCheckedChange = onShelfChange
                )
            }
        }
    }
}
