package com.smartcanteen.app.feature.student.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class Coupon(
    val id: Long,
    val title: String,
    val amount: Double,
    val threshold: Double,
    var claimed: Boolean
)

/** 优惠券页：后端暂无接口，先用本地模拟数据展示完整交互 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CouponScreen(onBack: () -> Unit) {
    var coupons by remember {
        mutableStateOf(
            listOf(
                Coupon(1, "满20减5", 5.0, 20.0, false),
                Coupon(2, "满30减8", 8.0, 30.0, false),
                Coupon(3, "新客立减3元", 3.0, 0.0, true),
                Coupon(4, "满50减12", 12.0, 50.0, false)
            )
        )
    }
    var tab by remember { mutableStateOf(0) }
    val tabs = listOf("领券中心", "我的券")
    val shown = coupons.filter { if (tab == 0) !it.claimed else it.claimed }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("优惠券") },
                navigationIcon = { TextButton(onClick = onBack) { Text("返回") } }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                tabs.forEachIndexed { index, label ->
                    Tab(selected = tab == index, onClick = { tab = index }, text = { Text(label) })
                }
            }
            if (shown.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text(if (tab == 0) "暂无可领优惠券" else "还没有优惠券",
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(shown) { coupon ->
                        Card(Modifier.fillMaxWidth()) {
                            Row(
                                Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(coupon.title, fontWeight = FontWeight.Bold)
                                    Text(
                                        if (coupon.threshold > 0) "满${coupon.threshold.toInt()}元可用" else "无门槛",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (tab == 0) {
                                    Button(onClick = {
                                        coupons = coupons.map {
                                            if (it.id == coupon.id) it.copy(claimed = true) else it
                                        }
                                    }) { Text("领取") }
                                } else {
                                    Text("¥${coupon.amount.toInt()}",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
