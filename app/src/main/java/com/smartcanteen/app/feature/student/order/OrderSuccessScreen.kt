package com.smartcanteen.app.feature.student.order

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.smartcanteen.app.core.model.OrderCreateVO
import com.smartcanteen.app.feature.student.common.InfoRow
import com.smartcanteen.app.feature.student.common.StudentCard
import com.smartcanteen.app.feature.student.common.StudentTopBar
import com.smartcanteen.app.feature.student.common.formatMoney
import com.smartcanteen.app.theme.CanteenLightOrange
import com.smartcanteen.app.theme.CanteenSuccess
import com.smartcanteen.app.theme.CanteenTextSecondary
import com.smartcanteen.app.theme.StudentPrimary

/**
 * 下单成功页：
 * - 自取/堂食单：取餐码放大醒目展示
 * - 配送单：无取餐码，展示配送状态与送达地点
 * - 保留原有 onDone 行为，同时提供「继续点餐」入口
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderSuccessScreen(
    order: OrderCreateVO,
    onDone: () -> Unit,
    onContinue: (() -> Unit)? = null
) {
    val isDelivery = order.deliveryType == 1
    val continueOrdering = onContinue ?: onDone

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { StudentTopBar(title = "下单成功") }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = CanteenSuccess,
                contentColor = Color.White
            ) {
                Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = "下单成功",
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            Text(
                text = "下单成功",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = StudentPrimary
            )
            Text(
                text = "订单已提交，请留意后续进度",
                style = MaterialTheme.typography.bodyMedium,
                color = CanteenTextSecondary
            )

            StudentCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    InfoRow("订单编号", order.orderNo ?: "—")
                    InfoRow(
                        "实付金额",
                        "¥${formatMoney(order.payAmount)}",
                        valueColor = StudentPrimary,
                        valueWeight = FontWeight.Bold
                    )
                }
            }

            if (!isDelivery) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = CanteenLightOrange,
                    contentColor = StudentPrimary
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "取餐码",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = order.pickupCode ?: "—",
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "请凭此码到档口取餐",
                            style = MaterialTheme.typography.bodySmall,
                            color = CanteenTextSecondary
                        )
                    }
                }
            } else {
                StudentCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "配送信息",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        InfoRow("送达地点", order.deliveryLocation ?: "—")
                        InfoRow("配送状态", "待分配")
                        InfoRow("配送费用", "¥${formatMoney(order.deliveryFee ?: 2.0)}")
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "配送单无取餐码，校园配送员接单后将送到指定地点",
                            style = MaterialTheme.typography.bodySmall,
                            color = CanteenTextSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = continueOrdering,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("继续点餐") }
                Button(
                    onClick = onDone,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("查看订单") }
            }
        }
    }
}
