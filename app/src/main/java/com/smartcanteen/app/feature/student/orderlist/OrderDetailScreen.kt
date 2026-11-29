package com.smartcanteen.app.feature.student.orderlist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.core.model.OrderVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.student.common.DishImage
import com.smartcanteen.app.feature.student.common.InfoRow
import com.smartcanteen.app.feature.student.common.OrderStatusTag
import com.smartcanteen.app.feature.student.common.StudentCard
import com.smartcanteen.app.feature.student.common.StudentConfirmDialog
import com.smartcanteen.app.feature.student.common.StudentError
import com.smartcanteen.app.feature.student.common.StudentLoading
import com.smartcanteen.app.feature.student.common.StudentTopBar
import com.smartcanteen.app.feature.student.common.formatMoney
import com.smartcanteen.app.feature.student.common.formatTime
import com.smartcanteen.app.feature.student.common.orderStatusText
import com.smartcanteen.app.theme.CanteenDivider
import com.smartcanteen.app.theme.CanteenLightOrange
import com.smartcanteen.app.theme.CanteenSuccess
import com.smartcanteen.app.theme.CanteenTextSecondary
import com.smartcanteen.app.theme.StudentPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    container: AppContainer,
    orderId: Long,
    onBack: () -> Unit
) {
    val vm: OrderDetailViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                OrderDetailViewModel(container, orderId) as T
        }
    )
    val state by vm.uiState.collectAsState()
    val actionMessage by vm.actionMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showReviewDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.setOnCancelled(onBack)
        vm.load()
    }
    LaunchedEffect(actionMessage) {
        actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearActionMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { StudentTopBar(title = "订单详情", onBack = onBack) }
    ) { padding ->
        when (val s = state) {
            OrderDetailUiState.Loading -> StudentLoading(
                Modifier.fillMaxSize().padding(padding)
            )

            is OrderDetailUiState.Error -> StudentError(
                message = s.message,
                onRetry = { vm.load() },
                modifier = Modifier.fillMaxSize().padding(padding)
            )

            is OrderDetailUiState.Success -> {
                val order = s.order
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StudentCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "订单信息",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                OrderStatusTag(order.status)
                            }
                            Spacer(Modifier.height(8.dp))
                            InfoRow("订单号", order.orderNo ?: "—")
                            InfoRow("档口", order.stallName ?: "—")
                            InfoRow("状态", orderStatusText(order.status))
                            InfoRow("下单时间", formatTime(order.createTime))
                        }
                    }

                    if (order.deliveryType == 1) {
                        StudentCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text(
                                    text = "配送信息",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(8.dp))
                                InfoRow("送达地点", order.deliveryLocation ?: "—")
                                InfoRow(
                                    "配送状态",
                                    deliveryStatusText(order.deliveryStatus)
                                )
                                if (!order.riderName.isNullOrBlank()) {
                                    InfoRow("配送员", order.riderName)
                                }
                                InfoRow("跑腿费", "¥${formatMoney(order.deliveryFee)}")
                            }
                        }
                    } else if (!order.pickupCode.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = CanteenLightOrange,
                            contentColor = StudentPrimary
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "取餐码",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = order.pickupCode,
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "请凭此码到档口取餐",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CanteenTextSecondary
                                )
                            }
                        }
                    }

                    StudentCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Restaurant,
                                    contentDescription = null,
                                    tint = StudentPrimary
                                )
                                Text(
                                    text = "菜品清单",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            val items = order.items.orEmpty()
                            if (items.isEmpty()) {
                                Text(
                                    text = "暂无菜品明细",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CanteenTextSecondary
                                )
                            } else {
                                items.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        DishImage(
                                            imageUrl = item.image,
                                            dishId = item.dishId,
                                            contentDescription = item.dishName,
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                text = item.dishName ?: "未命名菜品",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "单价 ¥${formatMoney(item.price)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CanteenTextSecondary
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "×${item.quantity ?: 0}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "¥${formatMoney((item.price ?: 0.0) * (item.quantity ?: 0))}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = StudentPrimary
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 10.dp),
                                color = CanteenDivider
                            )
                            InfoRow("菜品金额", "¥${formatMoney(order.totalAmount)}")
                            if ((order.discountAmount ?: 0.0) > 0) {
                                InfoRow(
                                    "优惠抵扣",
                                    "-¥${formatMoney(order.discountAmount)}",
                                    valueColor = CanteenSuccess
                                )
                            }
                            if (order.deliveryType == 1) {
                                InfoRow("跑腿费", "¥${formatMoney(order.deliveryFee)}")
                            }
                            InfoRow(
                                "实付金额",
                                "¥${formatMoney(order.payAmount)}",
                                valueColor = StudentPrimary,
                                valueWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (order.status == 0) {
                            OutlinedButton(
                                onClick = { showCancelDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("取消订单") }
                        }
                        if (order.status == 1) {
                            Button(
                                onClick = { showReviewDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("评价") }
                        }
                    }
                }
            }
        }
    }

    if (showCancelDialog) {
        StudentConfirmDialog(
            title = "取消订单",
            message = "确定要取消这笔订单吗？取消后将发起退款。",
            confirmText = "确定取消",
            onConfirm = {
                showCancelDialog = false
                vm.cancel()
            },
            onDismiss = { showCancelDialog = false }
        )
    }

    if (showReviewDialog) {
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text("评价订单") },
            text = {
                Text("评价功能待后端接口就绪后开放（当前 /api/review 返回 500）。\n\n界面与交互已预留，联调时可快速接入。")
            },
            confirmButton = {
                TextButton(onClick = { showReviewDialog = false }) { Text("知道了") }
            }
        )
    }
}

private fun deliveryStatusText(status: Int?) = when (status) {
    0 -> "待分配"
    1 -> "配送中"
    2 -> "已送达"
    else -> "—"
}
