package com.smartcanteen.app.feature.admin.complaints

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
fun AdminComplaintScreen(
    modifier: Modifier = Modifier,
    viewModel: AdminComplaintViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var pendingResolve by remember { mutableStateOf<AdminComplaint?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = "投诉处理",
            subtitle = "演示数据 · 优先处理高风险投诉，并记录升级与解决状态"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(
                label = "待处理",
                value = state.pendingCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "高优先级",
                value = state.highPriorityCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "已解决",
                value = state.resolvedCount.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("搜索学生、分类或投诉内容") },
            singleLine = true
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ComplaintFilter.entries) { filter ->
                FilterChip(
                    selected = state.filter == filter,
                    onClick = { viewModel.onFilterChange(filter) },
                    label = { Text(filter.label) }
                )
            }
        }

        if (state.complaints.isEmpty()) {
            EmptyStateCard(
                title = "没有匹配的投诉",
                description = "尝试更换关键词或处理状态"
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.complaints, key = { it.id }) { complaint ->
                    ComplaintCard(
                        complaint = complaint,
                        onEscalate = { viewModel.escalate(complaint.id) },
                        onResolve = { pendingResolve = complaint }
                    )
                }
            }
        }
    }

    pendingResolve?.let { complaint ->
        AlertDialog(
            onDismissRequest = { pendingResolve = null },
            title = { Text("完成投诉处理") },
            text = {
                Text("确认“${complaint.category}”投诉已经处理完成吗？")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resolve(complaint.id)
                        pendingResolve = null
                    }
                ) {
                    Text("标记已解决")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingResolve = null }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun ComplaintCard(
    complaint: AdminComplaint,
    onEscalate: () -> Unit,
    onResolve: () -> Unit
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
                        text = "${complaint.category} · ${complaint.studentName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = complaint.createdAt,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = complaint.status.label,
                    containerColor = when (complaint.status) {
                        ComplaintStatus.PENDING -> Color(0xFFFFF3E0)
                        ComplaintStatus.PROCESSING -> MaterialTheme.colorScheme.primaryContainer
                        ComplaintStatus.RESOLVED -> Color(0xFFE8F5E9)
                    },
                    contentColor = when (complaint.status) {
                        ComplaintStatus.PENDING -> Color(0xFFAD4E00)
                        ComplaintStatus.PROCESSING -> MaterialTheme.colorScheme.onPrimaryContainer
                        ComplaintStatus.RESOLVED -> Color(0xFF1B5E20)
                    }
                )
            }

            Text(
                text = complaint.content,
                style = MaterialTheme.typography.bodyMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = complaint.priority.label,
                    containerColor = if (complaint.priority == ComplaintPriority.HIGH) {
                        Color(0xFFFFEBEE)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    contentColor = if (complaint.priority == ComplaintPriority.HIGH) {
                        Color(0xFFB71C1C)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Spacer(Modifier.weight(1f))
                when (complaint.status) {
                    ComplaintStatus.PENDING -> Button(onClick = onEscalate) {
                        Text("升级处理")
                    }
                    ComplaintStatus.PROCESSING -> OutlinedButton(onClick = onResolve) {
                        Text("标记已解决")
                    }
                    ComplaintStatus.RESOLVED -> Text(
                        text = "处理完成",
                        color = Color(0xFF1B5E20),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
