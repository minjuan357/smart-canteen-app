package com.smartcanteen.app.feature.admin.logs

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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
fun AdminLogScreen(
    modifier: Modifier = Modifier,
    viewModel: AdminLogViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = "操作日志",
            subtitle = "演示数据 · 追踪审核、账号和配送相关的关键管理操作"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(
                label = "日志总数",
                value = state.totalCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "今日操作",
                value = state.todayCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "风险操作",
                value = state.riskyCount.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("搜索操作人、动作或对象") },
            singleLine = true
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AdminLogFilter.entries) { filter ->
                FilterChip(
                    selected = state.filter == filter,
                    onClick = { viewModel.onFilterChange(filter) },
                    label = { Text(filter.label) }
                )
            }
        }

        if (state.logs.isEmpty()) {
            EmptyStateCard(
                title = "没有匹配的日志",
                description = "尝试更换搜索关键词或操作类型"
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.logs, key = { it.id }) { log ->
                    AdminLogCard(log)
                }
            }
        }
    }
}

@Composable
private fun AdminLogCard(log: AdminLogEntry) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = log.action,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${log.operator} · ${log.time}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = log.type.label,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = log.target,
                style = MaterialTheme.typography.bodyMedium
            )
            if (log.risky) {
                StatusPill(
                    text = "风险操作",
                    containerColor = Color(0xFFFFEBEE),
                    contentColor = Color(0xFFB71C1C)
                )
            }
        }
    }
}
