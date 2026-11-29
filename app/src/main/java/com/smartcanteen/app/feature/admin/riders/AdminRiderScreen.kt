package com.smartcanteen.app.feature.admin.riders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.feature.common.EmptyStateCard
import com.smartcanteen.app.feature.common.MetricCard
import com.smartcanteen.app.feature.common.SectionHeader
import com.smartcanteen.app.feature.common.StatusPill

@Composable
fun AdminRiderScreen(
    modifier: Modifier = Modifier,
    viewModel: AdminRiderViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var pendingDisable by remember { mutableStateOf<AdminRider?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = "校园配送员管理",
            subtitle = "演示数据 · 停用后该配送员将无法登录配送员端"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(
                label = "配送员",
                value = state.totalCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "在岗",
                value = state.activeCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "配送中",
                value = state.deliveringCount.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("搜索配送员姓名或手机号") },
            singleLine = true
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AdminRiderFilter.entries) { filter ->
                FilterChip(
                    selected = state.filter == filter,
                    onClick = { viewModel.onFilterChange(filter) },
                    label = { Text(filter.label) }
                )
            }
        }

        if (state.riders.isEmpty()) {
            EmptyStateCard(
                title = "没有匹配的配送员",
                description = "尝试更换搜索关键词或筛选条件"
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.riders, key = { it.id }) { rider ->
                    AdminRiderCard(
                        rider = rider,
                        onActiveChange = { active ->
                            if (active) {
                                viewModel.setActive(rider.id, true)
                            } else {
                                pendingDisable = rider
                            }
                        }
                    )
                }
            }
        }
    }

    pendingDisable?.let { rider ->
        AlertDialog(
            onDismissRequest = { pendingDisable = null },
            title = { Text("停用配送员") },
            text = {
                Text("停用“${rider.name}”后，该账号将无法登录配送员端。确定继续吗？")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.setActive(rider.id, false)
                        pendingDisable = null
                    }
                ) {
                    Text("确认停用", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDisable = null }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun AdminRiderCard(
    rider: AdminRider,
    onActiveChange: (Boolean) -> Unit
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
                        text = rider.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${rider.phone} · 配送员编号 ${rider.id}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(text = if (rider.active) "在岗" else "已停用")
                Switch(
                    checked = rider.active,
                    onCheckedChange = onActiveChange
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RiderMetric("配送中", "${rider.activeOrderCount} 单")
                RiderMetric("累计送达", "${rider.deliveredCount} 单")
                RiderMetric("跑腿收入", "¥%.1f".format(rider.walletBalance))
            }
        }
    }
}

@Composable
private fun RiderMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
