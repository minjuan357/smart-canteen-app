package com.smartcanteen.app.feature.student.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.core.model.MessageVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.student.common.StudentCard
import com.smartcanteen.app.feature.student.common.StudentEmptyState
import com.smartcanteen.app.feature.student.common.StudentError
import com.smartcanteen.app.feature.student.common.StudentLoading
import com.smartcanteen.app.feature.student.common.StudentTopBar
import com.smartcanteen.app.feature.student.common.formatTime
import com.smartcanteen.app.theme.CanteenLightOrange
import com.smartcanteen.app.theme.CanteenTextSecondary
import com.smartcanteen.app.theme.StudentPrimary
import androidx.compose.ui.graphics.Color

/** 消息中心：数据来自真实接口 /api/message/page，已读状态走 POST /api/message/{id}/read。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageScreen(container: AppContainer, onBack: () -> Unit) {
    val vm: MessageViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MessageViewModel(container) as T
        }
    )
    val state by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { vm.load() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            StudentTopBar(
                title = if (state.unreadCount > 0) "消息中心 · ${state.unreadCount} 条未读" else "消息中心",
                onBack = onBack,
                actions = {
                    TextButton(
                        onClick = { vm.markAllRead() },
                        enabled = state.messages.isNotEmpty() && state.unreadCount > 0
                    ) { Text("全部已读") }
                }
            )
        }
    ) { padding ->
        when {
            state.loading -> StudentLoading(
                modifier = Modifier.padding(padding),
                message = "正在加载消息..."
            )

            state.error != null && state.messages.isEmpty() -> StudentError(
                message = state.error ?: "加载失败",
                onRetry = { vm.load() },
                modifier = Modifier.padding(padding)
            )

            state.messages.isEmpty() -> StudentEmptyState(
                icon = Icons.Filled.Notifications,
                title = "暂无消息",
                description = "订单、投诉和配送通知会在这里显示",
                modifier = Modifier.padding(padding)
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "数据来自真实接口 /api/message/page",
                        style = MaterialTheme.typography.bodySmall,
                        color = CanteenTextSecondary
                    )
                }
                items(state.messages) { message ->
                    MessageCard(
                        message = message,
                        onClick = { if (message.isRead != 1) message.id?.let { vm.markRead(it) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageCard(message: MessageVO, onClick: () -> Unit) {
    val unread = message.isRead != 1
    val icon: ImageVector = when (message.type) {
        1 -> Icons.Filled.ReceiptLong
        2 -> Icons.Filled.Storefront
        3 -> Icons.Filled.ConfirmationNumber
        4 -> Icons.Filled.LocalShipping
        else -> Icons.Filled.Notifications
    }
    val typeText = when (message.type) {
        1 -> "订单通知"
        2 -> "入驻通知"
        3 -> "投诉通知"
        4 -> "配送通知"
        else -> "系统公告"
    }

    StudentCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = CircleShape,
                color = CanteenLightOrange,
                contentColor = StudentPrimary
            ) {
                Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message.title ?: "消息",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (unread) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (unread) MaterialTheme.colorScheme.onSurface else CanteenTextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = formatTime(message.createTime),
                        style = MaterialTheme.typography.labelSmall,
                        color = CanteenTextSecondary
                    )
                }
                Text(
                    text = message.content ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = CanteenTextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CanteenLightOrange,
                        contentColor = StudentPrimary
                    ) {
                        Text(
                            text = typeText,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (unread) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = StudentPrimary,
                            contentColor = Color.White
                        ) {
                            Text(
                                text = "未读",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
