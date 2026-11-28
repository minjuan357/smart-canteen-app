package com.smartcanteen.app.feature.admin.profile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.feature.common.SectionHeader
import com.smartcanteen.app.feature.common.StatusPill

private enum class ProfileDialog {
    DEVICES,
    HELP,
    ABOUT
}

private enum class ProfilePage {
    HOME,
    ACCOUNT_DETAIL
}

@Composable
fun AdminProfileScreen(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AdminProfileViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var activeDialog by remember { mutableStateOf<ProfileDialog?>(null) }
    var page by remember { mutableStateOf(ProfilePage.HOME) }

    if (page == ProfilePage.ACCOUNT_DETAIL) {
        BackHandler { page = ProfilePage.HOME }
        AdminAccountDetailScreen(
            state = state,
            onBack = { page = ProfilePage.HOME },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = "我的",
            subtitle = "管理账号信息、系统设置与工作数据"
        )

        AdminIdentityCard(state)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileStat(
                value = state.reviewedStalls.toString(),
                label = "本月审核",
                modifier = Modifier.weight(1f)
            )
            ProfileStat(
                value = state.handledComplaints.toString(),
                label = "投诉处理",
                modifier = Modifier.weight(1f)
            )
            ProfileStat(
                value = state.operationCount.toString(),
                label = "操作记录",
                modifier = Modifier.weight(1f)
            )
        }

        ProfileSection(title = "账号与安全") {
            ProfileMenuRow(
                icon = "ID",
                title = "管理员账号",
                subtitle = "@${state.username} · ${state.roleLabel}",
                onClick = { page = ProfilePage.ACCOUNT_DETAIL }
            )
            ProfileDivider()
            ProfileMenuRow(
                icon = "DEV",
                title = "登录设备",
                subtitle = "查看当前账号的登录记录",
                onClick = { activeDialog = ProfileDialog.DEVICES }
            )
        }

        ProfileSection(title = "应用设置") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingIcon("MSG")
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = "消息通知",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "审核、投诉和系统告警提醒",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = state.notificationsEnabled,
                    onCheckedChange = viewModel::setNotificationsEnabled
                )
            }
            ProfileDivider()
            ProfileMenuRow(
                icon = "?",
                title = "帮助与使用说明",
                subtitle = "管理端常见问题和操作指南",
                onClick = { activeDialog = ProfileDialog.HELP }
            )
            ProfileDivider()
            ProfileMenuRow(
                icon = "i",
                title = "关于智慧校园食堂",
                subtitle = "版本 1.0.0 · Android Compose",
                onClick = { activeDialog = ProfileDialog.ABOUT }
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "最近登录",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = state.lastLogin,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "退出管理账号",
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(18.dp))
    }

    when (activeDialog) {
        ProfileDialog.DEVICES -> InfoDialog(
            title = "登录设备",
            message = "当前设备：Pixel 6 API 34\n登录时间：今天 08:42\n\n历史设备：\n• Windows Chrome · 昨天 21:16\n• Pixel 6 API 34 · 3 天前",
            onDismiss = { activeDialog = null }
        )
        ProfileDialog.HELP -> InfoDialog(
            title = "帮助与使用说明",
            message = "管理端可完成用户管理、档口审核、配送调度、优惠券发放、操作日志和投诉处理。\n\n遇到无法加载的数据，先检查后端服务与网络连接。",
            onDismiss = { activeDialog = null }
        )
        ProfileDialog.ABOUT -> InfoDialog(
            title = "关于",
            message = "智慧校园食堂点餐 App\n版本：1.0.0\n技术栈：Kotlin + Jetpack Compose + Material 3",
            onDismiss = { activeDialog = null }
        )
        null -> Unit
    }
}

@Composable
private fun AdminIdentityCard(state: AdminProfileUiState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .background(Color.White.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.displayName.take(1),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = state.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = state.phone,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                    StatusPill(
                        text = state.roleLabel,
                        containerColor = Color.White.copy(alpha = 0.2f),
                        contentColor = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProfileSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: String,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingIcon(icon)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (onClick != null) {
            Text(
                text = "›",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingIcon(label: String) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun ProfileDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 64.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    )
}

@Composable
private fun InfoDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("知道了")
            }
        }
    )
}
