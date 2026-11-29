package com.smartcanteen.app.feature.student.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.core.model.ComplaintVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.student.common.StudentCard
import com.smartcanteen.app.feature.student.common.StudentEmptyState
import com.smartcanteen.app.feature.student.common.StudentError
import com.smartcanteen.app.feature.student.common.StudentLoading
import com.smartcanteen.app.feature.student.common.StudentTopBar
import com.smartcanteen.app.feature.student.common.formatMoney
import com.smartcanteen.app.feature.student.common.formatTime
import com.smartcanteen.app.theme.CanteenError
import com.smartcanteen.app.theme.CanteenLightOrange
import com.smartcanteen.app.theme.CanteenSuccess
import com.smartcanteen.app.theme.CanteenTextSecondary
import com.smartcanteen.app.theme.StudentPrimary
import com.smartcanteen.app.theme.StudentPrimaryDark

private val complaintTypes = listOf(
    1 to "菜品质量",
    2 to "漏发缺件",
    3 to "配送问题",
    4 to "服务态度"
)

/** 投诉建议：数据来自真实接口 /api/complaint/mine，提交走 POST /api/complaint。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintScreen(container: AppContainer, onBack: () -> Unit) {
    val vm: ComplaintViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ComplaintViewModel(container) as T
        }
    )
    val state by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDialog by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(1) }
    var selectedOrderId by remember { mutableStateOf<Long?>(null) }
    val maxLength = 300
    val validInput = input.trim().length in 5..maxLength

    LaunchedEffect(Unit) { vm.load() }
    LaunchedEffect(state.orders) {
        if (selectedOrderId == null) selectedOrderId = state.orders.firstOrNull()?.id
    }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            if (it == "投诉已提交，可在列表查看处理进度") {
                input = ""
                showDialog = false
            }
            vm.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            StudentTopBar(
                title = "投诉建议",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showDialog = true }) {
                        Icon(Icons.Filled.Add, contentDescription = "提交投诉")
                    }
                }
            )
        }
    ) { padding ->
        when {
            state.loading -> StudentLoading(
                modifier = Modifier.padding(padding),
                message = "正在加载投诉记录..."
            )

            state.error != null && state.complaints.isEmpty() -> StudentError(
                message = state.error ?: "加载失败",
                onRetry = { vm.load() },
                modifier = Modifier.padding(padding)
            )

            state.complaints.isEmpty() -> StudentEmptyState(
                icon = Icons.Filled.EditNote,
                title = "暂无投诉记录",
                description = "如有问题可以提交投诉，进度会在这里显示",
                action = { Button(onClick = { showDialog = true }) { Text("提交投诉") } },
                modifier = Modifier.padding(padding)
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "数据来自真实接口 /api/complaint/mine",
                        style = MaterialTheme.typography.bodySmall,
                        color = CanteenTextSecondary
                    )
                }
                items(state.complaints) { complaint -> ComplaintCard(complaint) }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { if (!state.submitting) showDialog = false },
            title = { Text("提交投诉") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "关联订单",
                        style = MaterialTheme.typography.bodySmall,
                        color = CanteenTextSecondary
                    )
                    if (state.orders.isEmpty()) {
                        Text(
                            text = "暂无可投诉订单，请先下单后再提交投诉",
                            style = MaterialTheme.typography.bodySmall,
                            color = CanteenError
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.orders) { order ->
                                FilterChip(
                                    selected = selectedOrderId == order.id,
                                    onClick = { selectedOrderId = order.id },
                                    enabled = !state.submitting,
                                    label = { Text(order.orderNo ?: "订单#${order.id}") }
                                )
                            }
                        }
                    }

                    Text(
                        text = "投诉类型",
                        style = MaterialTheme.typography.bodySmall,
                        color = CanteenTextSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        complaintTypes.forEach { (value, label) ->
                            FilterChip(
                                selected = selectedType == value,
                                onClick = { selectedType = value },
                                enabled = !state.submitting,
                                label = { Text(label) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = input,
                        onValueChange = { if (it.length <= maxLength) input = it },
                        label = { Text("投诉内容") },
                        placeholder = { Text("请描述遇到的问题，至少 5 个字") },
                        minLines = 4,
                        enabled = !state.submitting,
                        isError = input.isNotBlank() && !validInput,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (input.isNotBlank() && !validInput) {
                            Text(
                                text = "内容需 5-300 字",
                                style = MaterialTheme.typography.labelSmall,
                                color = CanteenError
                            )
                        } else {
                            Text(
                                text = "提交后将同步到商家和管理端",
                                style = MaterialTheme.typography.labelSmall,
                                color = CanteenTextSecondary
                            )
                        }
                        Text(
                            text = "${input.length}/$maxLength",
                            style = MaterialTheme.typography.labelSmall,
                            color = CanteenTextSecondary
                        )
                    }
                    if (state.submitting) {
                        Text(
                            text = "正在提交...",
                            style = MaterialTheme.typography.bodySmall,
                            color = CanteenTextSecondary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedOrderId?.let { vm.submit(it, selectedType, input) }
                    },
                    enabled = selectedOrderId != null && validInput && !state.submitting
                ) { Text(if (state.submitting) "提交中" else "提交") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        input = ""
                        showDialog = false
                    },
                    enabled = !state.submitting
                ) { Text("取消") }
            }
        )
    }
}

@Composable
private fun ComplaintCard(complaint: ComplaintVO) {
    val typeText = complaintTypes.firstOrNull { it.first == complaint.type }?.second ?: "其他"
    val statusText = when (complaint.status) {
        0 -> "待处理"
        1 -> "商家已回应"
        2 -> "管理员已裁定"
        else -> "状态未知"
    }
    val statusColor = when (complaint.status) {
        0 -> StudentPrimaryDark
        1 -> StudentPrimary
        2 -> CanteenSuccess
        else -> CanteenTextSecondary
    }

    StudentCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CanteenLightOrange,
                        contentColor = StudentPrimary
                    ) {
                        Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.EditNote,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = typeText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CanteenLightOrange,
                    contentColor = statusColor
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = complaint.content ?: "",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "订单 ${complaint.orderNo ?: "#${complaint.orderId ?: "—"}"} · ${complaint.stallName ?: "档口未知"}",
                style = MaterialTheme.typography.bodySmall,
                color = CanteenTextSecondary
            )
            if (complaint.escalated == 1) {
                Text(
                    text = "已超时升级至管理员处理",
                    style = MaterialTheme.typography.labelMedium,
                    color = CanteenError
                )
            }

            if (!complaint.reply.isNullOrBlank()) {
                Text(
                    text = "商家回应：${complaint.reply}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CanteenTextSecondary
                )
            }
            if (complaint.status == 2) {
                Text(
                    text = when (complaint.result) {
                        1 -> "裁定结果：成立${if ((complaint.refundAmount ?: 0.0) > 0) " · 退款 ¥${formatMoney(complaint.refundAmount)}" else ""}"
                        0 -> "裁定结果：不成立"
                        else -> "裁定结果：${complaint.verdict ?: "—"}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor
                )
                if (!complaint.verdict.isNullOrBlank()) {
                    Text(
                        text = "裁定说明：${complaint.verdict}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CanteenTextSecondary
                    )
                }
            }

            Text(
                text = "提交时间 ${formatTime(complaint.createTime)}",
                style = MaterialTheme.typography.labelSmall,
                color = CanteenTextSecondary
            )
        }
    }
}
