package com.smartcanteen.app.feature.student.orderlist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.core.model.OrderVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.student.common.DishImage
import com.smartcanteen.app.feature.student.common.OrderStatusTag
import com.smartcanteen.app.feature.student.common.StudentCard
import com.smartcanteen.app.feature.student.common.StudentConfirmDialog
import com.smartcanteen.app.feature.student.common.StudentEmptyState
import com.smartcanteen.app.feature.student.common.StudentError
import com.smartcanteen.app.feature.student.common.StudentLoading
import com.smartcanteen.app.feature.student.common.formatMoney
import com.smartcanteen.app.feature.student.common.formatTime
import com.smartcanteen.app.theme.CanteenLightOrange
import com.smartcanteen.app.theme.CanteenTextSecondary
import com.smartcanteen.app.theme.StudentPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderListScreen(
    container: AppContainer,
    onOpenDetail: (Long) -> Unit,
    onGoOrder: (() -> Unit)? = null
) {
    val goOrder = onGoOrder ?: {}
    val vm: OrderListViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = OrderListViewModel(container) as T
        }
    )
    val state by vm.uiState.collectAsState()
    val actionMessage by vm.actionMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val tabs = listOf("全部", "待处理", "已完成", "已取消")
    val statusOf = listOf(null, 0, 1, 2)
    var selectedTab by remember { mutableStateOf(0) }
    var pendingCancelId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) { vm.load(null) }
    LaunchedEffect(actionMessage) {
        actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearActionMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = StudentPrimary
            ) {
                tabs.forEachIndexed { index, label ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            vm.load(statusOf[index])
                        },
                        text = { Text(label) },
                        selectedContentColor = StudentPrimary,
                        unselectedContentColor = CanteenTextSecondary
                    )
                }
            }

            when (val s = state) {
                OrderListUiState.Loading -> StudentLoading(Modifier.fillMaxSize())

                is OrderListUiState.Error -> StudentError(
                    message = s.message,
                    onRetry = { vm.load(statusOf[selectedTab]) },
                    modifier = Modifier.fillMaxSize()
                )

                is OrderListUiState.Success -> {
                    if (s.orders.isEmpty()) {
                        StudentEmptyState(
                            icon = Icons.Filled.ReceiptLong,
                            title = when (selectedTab) {
                                1 -> "暂无待处理订单"
                                2 -> "暂无已完成订单"
                                3 -> "暂无已取消订单"
                                else -> "暂无订单"
                            },
                            description = "下单后可以在这里查看进度与取餐码",
                            action = { Button(onClick = goOrder) { Text("去点餐") } },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 12.dp,
                                bottom = 24.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(s.orders) { order ->
                                OrderCard(
                                    order = order,
                                    onClick = { order.id?.let(onOpenDetail) },
                                    onCancel = { id -> pendingCancelId = id }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingCancelId?.let { orderId ->
        StudentConfirmDialog(
            title = "取消订单",
            message = "确定要取消这笔订单吗？取消后将发起退款。",
            confirmText = "确定取消",
            onConfirm = {
                vm.cancel(orderId)
                pendingCancelId = null
            },
            onDismiss = { pendingCancelId = null }
        )
    }
}

@Composable
private fun OrderCard(order: OrderVO, onClick: () -> Unit, onCancel: (Long) -> Unit) {
    StudentCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "订单号 ${order.orderNo ?: "—"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CanteenTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                OrderStatusTag(order.status)
            }

            Text(
                text = order.stallName ?: "档口",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            val items = order.items.orEmpty()
            if (items.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.take(2).forEach { item ->
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DishImage(
                                imageUrl = item.image,
                                dishId = item.dishId,
                                contentDescription = item.dishName,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = item.dishName ?: "未命名",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "×${item.quantity ?: 0}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CanteenTextSecondary
                                )
                            }
                        }
                    }
                    if (items.size > 2) {
                        Surface(
                            shape = CircleShape,
                            color = CanteenLightOrange,
                            contentColor = StudentPrimary
                        ) {
                            Text(
                                text = "+${items.size - 2}",
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            if (order.deliveryType == 1) {
                Text(
                    text = "配送至：${order.deliveryLocation ?: "—"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CanteenTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else if (!order.pickupCode.isNullOrBlank()) {
                Text(
                    text = "取餐码：${order.pickupCode}",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudentPrimary,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "实付",
                        style = MaterialTheme.typography.labelSmall,
                        color = CanteenTextSecondary
                    )
                    Text(
                        text = "¥${formatMoney(order.payAmount)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = StudentPrimary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (order.deliveryType == 1) "校内配送" else "到店自取",
                        style = MaterialTheme.typography.labelSmall,
                        color = CanteenTextSecondary
                    )
                    Text(
                        text = formatTime(order.createTime),
                        style = MaterialTheme.typography.bodySmall,
                        color = CanteenTextSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (order.status == 0 && order.id != null) {
                    val orderId = order.id
                    TextButton(onClick = { onCancel(orderId) }) {
                        Text("取消订单", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onClick) { Text("查看详情") }
            }
        }
    }
}
