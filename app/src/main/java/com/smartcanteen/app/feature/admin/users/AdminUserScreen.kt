package com.smartcanteen.app.feature.admin.users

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
fun AdminUserScreen(
    modifier: Modifier = Modifier,
    viewModel: AdminUserViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var pendingDisable by remember { mutableStateOf<AdminUser?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = "用户管理",
            subtitle = "演示数据 · 搜索账号、筛选角色并控制账号是否可登录"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(
                label = "用户总数",
                value = state.totalCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "正常",
                value = state.enabledCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "已禁用",
                value = state.disabledCount.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("搜索昵称、账号或手机号") },
            singleLine = true
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AdminUserFilter.entries) { filter ->
                FilterChip(
                    selected = state.filter == filter,
                    onClick = { viewModel.onFilterChange(filter) },
                    label = { Text(filter.label) }
                )
            }
        }

        if (state.users.isEmpty()) {
            EmptyStateCard(
                title = "没有匹配的用户",
                description = "尝试更换关键词或筛选条件"
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.users, key = { it.id }) { user ->
                    AdminUserCard(
                        user = user,
                        onEnabledChange = { enabled ->
                            if (enabled) {
                                viewModel.setEnabled(user.id, true)
                            } else {
                                pendingDisable = user
                            }
                        }
                    )
                }
            }
        }
    }

    pendingDisable?.let { user ->
        AlertDialog(
            onDismissRequest = { pendingDisable = null },
            title = { Text("禁用账号") },
            text = { Text("禁用“${user.nickname}”后，该账号将无法登录，确定继续吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.setEnabled(user.id, false)
                        pendingDisable = null
                    }
                ) {
                    Text("禁用", color = MaterialTheme.colorScheme.error)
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
private fun AdminUserCard(
    user: AdminUser,
    onEnabledChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = user.nickname,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    StatusPill(
                        text = user.role.label,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Text(
                    text = "@${user.username} · ${user.phone}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (user.enabled) {
                        "正常 · 最近活跃 ${user.lastActive}"
                    } else {
                        "已禁用 · 无法登录"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (user.enabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = user.enabled,
                onCheckedChange = onEnabledChange
            )
        }
    }
}
