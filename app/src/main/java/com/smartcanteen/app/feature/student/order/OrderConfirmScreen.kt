package com.smartcanteen.app.feature.student.order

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
import com.smartcanteen.app.core.model.CartVO
import com.smartcanteen.app.core.model.OrderCreateVO
import com.smartcanteen.app.core.network.AppContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderConfirmScreen(
    container: AppContainer,
    items: List<CartVO>,
    onBack: () -> Unit,
    onSuccess: (OrderCreateVO) -> Unit
) {
    val vm: OrderConfirmViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                OrderConfirmViewModel(container, items) as T
        }
    )
    val s by vm.uiState.collectAsState()
    var mealIndex by remember { mutableStateOf(0) } // 0 自取 / 1 堂食 / 2 配送（堂食暂按自取口径）

    LaunchedEffect(s.success) {
        s.success?.let { onSuccess(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("确认订单") },
                navigationIcon = { TextButton(onClick = onBack) { Text("返回") } }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("实付", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "¥${String.format("%.2f", s.payAmount)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = { vm.submit() },
                        enabled = !s.submitting
                    ) {
                        Text(if (s.submitting) "提交中..." else "提交订单")
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SectionCard(title = "就餐方式") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("到店自取", "堂食", "校内配送").forEachIndexed { index, label ->
                        FilterChip(
                            selected = mealIndex == index,
                            onClick = {
                                mealIndex = index
                                vm.setDeliveryType(if (index == 2) 1 else 0)
                            },
                            label = { Text(label) }
                        )
                    }
                }
                Text(
                    text = if (s.deliveryType == 1)
                        "配送单将收取 ¥2 跑腿费，优惠券不抵扣；送达后结算给校园配送员"
                    else
                        "自取 / 堂食单下单后展示取餐码，凭码取餐",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            } }

            if (s.deliveryType == 1) {
                item { SectionCard(title = "校内送达地点") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("宿舍楼", "图书馆", "教学楼", "自定义").forEach { preset ->
                            FilterChip(
                                selected = s.locationPreset == preset,
                                onClick = { vm.setLocationPreset(preset) },
                                label = { Text(preset) }
                            )
                        }
                    }
                    if (s.locationPreset == "自定义") {
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = s.customLocation,
                            onValueChange = { vm.setCustomLocation(it) },
                            label = { Text("输入具体楼栋") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } }
            }

            item { SectionCard(title = "菜品清单") {
                s.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${item.dishName ?: "未命名"} ×${item.quantity ?: 0}")
                        Text("¥${String.format("%.2f", (item.price ?: 0.0) * (item.quantity ?: 0))}")
                    }
                }
            } }

            item { SectionCard(title = "费用明细") {
                FeeRow("菜品金额", "¥${String.format("%.2f", s.dishTotal)}")
                if (s.deliveryType == 1) {
                    FeeRow("跑腿费（券不抵扣）", "¥${String.format("%.2f", s.deliveryFee)}")
                }
                FeeRow("优惠券", "暂无可用")
                HorizontalDivider(Modifier.padding(vertical = 6.dp))
                FeeRow("实付金额", "¥${String.format("%.2f", s.payAmount)}", bold = true)
                Spacer(Modifier.height(8.dp))
                Text(
                    "钱包余额：¥${String.format("%.2f", s.walletBalance)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (s.walletBalance >= s.payAmount)
                        MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error
                )
            } }

            if (s.error != null) {
                item {
                    Text(
                        s.error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun FeeRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Text(value, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
    }
}
