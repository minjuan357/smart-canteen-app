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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.KeyboardType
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
    var pendingDelete by remember { mutableStateOf<MerchantDish?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = "菜品管理",
            subtitle = "演示数据 · 管理交互保留，真实菜品请切到「真实接口」页",
            trailing = {
                Button(onClick = viewModel::startCreateDish) {
                    Text("新增菜品")
                }
            }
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
                        onEdit = { viewModel.startEditDish(dish) },
                        onDelete = { pendingDelete = dish },
                        onShelfChange = { viewModel.setOnShelf(dish.id, it) },
                        onStockChange = { delta ->
                            viewModel.changeStock(dish.id, dish.dailyStock, delta)
                        }
                    )
                }
            }
        }
    }

    state.editorTarget?.let { target ->
        MerchantDishEditorDialog(
            target = target,
            onDismiss = viewModel::dismissDishEditor,
            onSave = viewModel::saveDish
        )
    }

    pendingDelete?.let { dish ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("删除菜品") },
            text = { Text("确定删除“${dish.name}”吗？删除后不能恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteDish(dish.id)
                        pendingDelete = null
                    }
                ) {
                    Text(
                        text = "删除",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun MerchantDishCard(
    dish: MerchantDish,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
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
                TextButton(onClick = onEdit) {
                    Text("编辑")
                }
                TextButton(onClick = onDelete) {
                    Text(
                        text = "删除",
                        color = MaterialTheme.colorScheme.error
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

@Composable
private fun MerchantDishEditorDialog(
    target: MerchantDishEditorTarget,
    onDismiss: () -> Unit,
    onSave: (MerchantDishDraft) -> Unit
) {
    val existing = (target as? MerchantDishEditorTarget.Edit)?.dish
    var name by remember(target) { mutableStateOf(existing?.name.orEmpty()) }
    var category by remember(target) { mutableStateOf(existing?.category.orEmpty()) }
    var price by remember(target) {
        mutableStateOf(existing?.price?.toString().orEmpty())
    }
    var stock by remember(target) {
        mutableStateOf(existing?.dailyStock?.toString().orEmpty())
    }

    val parsedPrice = price.toDoubleOrNull()
    val parsedStock = stock.toIntOrNull()
    val canSave = name.isNotBlank() &&
        category.isNotBlank() &&
        parsedPrice != null &&
        parsedPrice > 0.0 &&
        parsedStock != null &&
        parsedStock >= 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (existing == null) "新增菜品" else "编辑菜品")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("菜品名称") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("分类") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("价格") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = stock,
                        onValueChange = { stock = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("每日限量") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                if (!canSave && (name.isNotBlank() || price.isNotBlank() || stock.isNotBlank())) {
                    Text(
                        text = "请填写名称和分类，价格需大于 0，库存不能小于 0。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val savedPrice = parsedPrice
                    val savedStock = parsedStock
                    if (savedPrice != null && savedStock != null) {
                        onSave(
                            MerchantDishDraft(
                                name = name,
                                category = category,
                                price = savedPrice,
                                dailyStock = savedStock
                            )
                        )
                    }
                },
                enabled = canSave
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
