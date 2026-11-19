package com.smartcanteen.app.feature.student.orderlist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.core.model.OrderVO
import com.smartcanteen.app.core.network.AppContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderListScreen(
    container: AppContainer,
    onOpenDetail: (Long) -> Unit
) {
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

    LaunchedEffect(Unit) { vm.load(null) }
    LaunchedEffect(actionMessage) {
        actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearActionMessage()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, label ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            vm.load(statusOf[index])
                        },
                        text = { Text(label) }
                    )
                }
            }

            when (val s = state) {
                OrderListUiState.Loading -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                is OrderListUiState.Error -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(s.message, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { vm.load(statusOf[selectedTab]) }) { Text("重试") }
                    }
                }

                is OrderListUiState.Success -> {
                    if (s.orders.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("暂无订单", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(s.orders) { order ->
                                OrderCard(
                                    order = order,
                                    onClick = { order.id?.let(onOpenDetail) },
                                    onCancel = { order.id?.let { vm.cancel(it) } }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderCard(order: OrderVO, onClick: () -> Unit, onCancel: () -> Unit) {
    val statusText = when (order.status) {
        0 -> "待处理"
        1 -> "已完成"
        2 -> "已取消"
        else -> "未知"
    }
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("订单号 ${order.orderNo ?: "—"}", style = MaterialTheme.typography.bodySmall)
                Text(statusText, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            Text(order.stallName ?: "档口", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text("实付 ¥${String.format("%.2f", order.payAmount ?: 0.0)}")
            if (order.deliveryType == 1) {
                Text("配送至：${order.deliveryLocation ?: "—"}", style = MaterialTheme.typography.bodySmall)
            } else if (!order.pickupCode.isNullOrBlank()) {
                Text("取餐码：${order.pickupCode}", style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (order.status == 0) {
                    TextButton(onClick = onCancel) {
                        Text("取消订单", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onClick) { Text("查看详情") }
            }
        }
    }
}
