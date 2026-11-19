package com.smartcanteen.app.feature.student.order

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.smartcanteen.app.core.model.OrderCreateVO

/**
 * 下单成功页：
 * - 自取/堂食单：取餐码放大醒目展示（本单主线验收点）
 * - 配送单：无取餐码，展示配送状态与送达地点
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderSuccessScreen(
    order: OrderCreateVO,
    onDone: () -> Unit
) {
    val isDelivery = order.deliveryType == 1

    Scaffold(
        topBar = { TopAppBar(title = { Text("下单成功") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("✅", style = MaterialTheme.typography.displayLarge)
            Text("下单成功", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text("订单号：${order.orderNo ?: "—"}")
            Text("实付：¥${String.format("%.2f", order.payAmount ?: 0.0)}")

            if (!isDelivery) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("取餐码", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = order.pickupCode ?: "—",
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("请凭此码到档口取餐", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text("配送信息", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(12.dp))
                        InfoRow("送达地点", order.deliveryLocation ?: "—")
                        InfoRow("配送状态", "待分配")
                        InfoRow("跑腿费", "¥${String.format("%.2f", order.deliveryFee ?: 2.0)}（已担保，送达后结算）")
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "配送单无取餐码，校园配送员接单后将送到指定地点",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))
            Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                Text("完成")
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
    }
}
