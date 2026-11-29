package com.smartcanteen.app.feature.admin.stalls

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
fun AdminStallScreen(
    modifier: Modifier = Modifier,
    viewModel: AdminStallViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var pendingReject by remember { mutableStateOf<AdminStall?>(null) }
    var rejectionReason by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = "档口审核",
            subtitle = "演示数据 · 核对经营信息，决定是否允许档口上线"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(
                label = "待审核",
                value = state.pendingCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "已通过",
                value = state.approvedCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "已驳回",
                value = state.rejectedCount.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(StallReviewFilter.entries) { filter ->
                FilterChip(
                    selected = state.filter == filter,
                    onClick = { viewModel.onFilterChange(filter) },
                    label = { Text(filter.label) }
                )
            }
        }

        if (state.stalls.isEmpty()) {
            EmptyStateCard(
                title = "当前没有档口记录",
                description = "切换筛选条件查看其他审核状态"
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.stalls, key = { it.id }) { stall ->
                    AdminStallCard(
                        stall = stall,
                        onApprove = { viewModel.approve(stall.id) },
                        onReject = {
                            rejectionReason = ""
                            pendingReject = stall
                        }
                    )
                }
            }
        }
    }

    pendingReject?.let { stall ->
        AlertDialog(
            onDismissRequest = { pendingReject = null },
            title = { Text("驳回档口") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("请填写驳回“${stall.name}”的原因。")
                    OutlinedTextField(
                        value = rejectionReason,
                        onValueChange = { rejectionReason = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("驳回原因") },
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.reject(stall.id, rejectionReason)
                        pendingReject = null
                    },
                    enabled = rejectionReason.isNotBlank()
                ) {
                    Text("确认驳回", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingReject = null }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun AdminStallCard(
    stall: AdminStall,
    onApprove: () -> Unit,
    onReject: () -> Unit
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
                        text = stall.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${stall.owner} · ${stall.location}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = stall.status.label,
                    containerColor = when (stall.status) {
                        StallReviewStatus.PENDING -> Color(0xFFFFF3E0)
                        StallReviewStatus.APPROVED -> Color(0xFFE8F5E9)
                        StallReviewStatus.REJECTED -> Color(0xFFFFEBEE)
                    },
                    contentColor = when (stall.status) {
                        StallReviewStatus.PENDING -> Color(0xFFAD4E00)
                        StallReviewStatus.APPROVED -> Color(0xFF1B5E20)
                        StallReviewStatus.REJECTED -> Color(0xFFB71C1C)
                    }
                )
            }

            Text(
                text = "提交时间：${stall.submittedAt}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            stall.rejectionReason?.let { reason ->
                Text(
                    text = "驳回原因：$reason",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (stall.status == StallReviewStatus.PENDING) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onReject,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("驳回")
                    }
                    Button(
                        onClick = onApprove,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("审核通过")
                    }
                }
            }
        }
    }
}
