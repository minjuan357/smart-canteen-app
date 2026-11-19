package com.smartcanteen.app.feature.student.orderlist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.core.model.OrderVO
import com.smartcanteen.app.core.network.AppContainer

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
        topBar = {
            TopAppBar(
                title = { Text("订单详情") },
                navigationIcon = { TextButton(onClick = onBack) { Text("返回") } }
            )
        }
    ) { padding ->
        when (val s = state) {
            OrderDetailUiState.Loading -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            is OrderDetailUiState.Error -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(s.message, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { vm.load() }) { Text("重试") }
                }
            }

            is OrderDetailUiState.Success -> {
                val order = s.order
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            DetailRow("订单号", order.orderNo ?: "—")
                            DetailRow("档口", order.stallName ?: "—")
                            DetailRow("状态", statusText(order.status))
                            DetailRow("实付", "¥${String.format("%.2f", order.payAmount ?: 0.0)}")
                            DetailRow("下单时间", order.createTime ?: "—")
                        }
                    }

                    if (order.deliveryType == 1) {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text("配送信息", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                DetailRow("送达地点", order.deliveryLocation ?: "—")
                                DetailRow("配送状态", deliveryStatusText(order.deliveryStatus))
                                if (!order.riderName.isNullOrBlank()) {
                                    DetailRow("配送员", order.riderName)
                                }
                                DetailRow("跑腿费", "¥${String.format("%.2f", order.deliveryFee ?: 0.0)}")
                            }
                        }
                    } else if (!order.pickupCode.isNullOrBlank()) {
                        Card(
                            Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("取餐码", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    order.pickupCode,
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text("菜品", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            order.items.orEmpty().forEach { item ->
                                DetailRow(
                                    "${item.dishName ?: "未命名"} ×${item.quantity ?: 0}",
                                    "¥${String.format("%.2f", (item.price ?: 0.0) * (item.quantity ?: 0))}"
                                )
                            }
                        }
                    }

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (order.status == 0) {
                            OutlinedButton(
                                onClick = { vm.cancel() },
                                modifier = Modifier.weight(1f)
                            ) { Text("取消订单") }
                        }
                        if (order.status == 1) {
                            Button(
                                onClick = { showReviewDialog = true },
                                modifier = Modifier.weight(1f)
                            ) { Text("评价") }
                        }
                    }
                }
            }
        }
    }

    if (showReviewDialog) {
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text("评价订单") },
            text = { Text("评价功能待后端接口就绪后开放（当前 /api/review 返回 500）。\n\n界面与交互已预留，联调时可快速接入。") },
            confirmButton = {
                TextButton(onClick = { showReviewDialog = false }) { Text("知道了") }
            }
        )
    }
}

private fun statusText(status: Int?) = when (status) {
    0 -> "待处理"
    1 -> "已完成"
    2 -> "已取消"
    else -> "未知"
}

private fun deliveryStatusText(status: Int?) = when (status) {
    0 -> "待分配"
    1 -> "配送中"
    2 -> "已送达"
    else -> "—"
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium, textAlign = TextAlign.End)
    }
}
