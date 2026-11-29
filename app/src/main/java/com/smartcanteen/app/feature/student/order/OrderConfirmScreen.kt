package com.smartcanteen.app.feature.student.order

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.core.model.CartVO
import com.smartcanteen.app.core.model.OrderCreateVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.student.common.DishImage
import com.smartcanteen.app.feature.student.common.StudentCard
import com.smartcanteen.app.feature.student.common.StudentTopBar
import com.smartcanteen.app.feature.student.common.formatMoney
import com.smartcanteen.app.theme.CanteenError
import com.smartcanteen.app.theme.CanteenLightOrange
import com.smartcanteen.app.theme.CanteenTextSecondary
import com.smartcanteen.app.theme.StudentPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderConfirmScreen(
    container: AppContainer,
    items: List<CartVO>,
    onBack: () -> Unit,
    onSuccess: (OrderCreateVO) -> Unit,
    onRecharge: (() -> Unit)? = null
) {
    val vm: OrderConfirmViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                OrderConfirmViewModel(container, items) as T
        }
    )
    val s by vm.uiState.collectAsState()
    val recharge = onRecharge ?: {}
    var mealIndex by remember { mutableStateOf(0) } // 0 自取 / 1 堂食 / 2 配送（堂食暂按自取口径）
    val insufficientBalance = s.walletBalance < s.payAmount
    val deliveryLocationMissing = s.deliveryType == 1 && s.deliveryLocation.isBlank()

    LaunchedEffect(s.success) {
        s.success?.let { onSuccess(it) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { StudentTopBar(title = "确认订单", onBack = onBack) },
        bottomBar = {
            Surface(
                color = Color.White,
                tonalElevation = 3.dp,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "实付金额",
                            style = MaterialTheme.typography.labelSmall,
                            color = CanteenTextSecondary
                        )
                        Text(
                            text = "¥${formatMoney(s.payAmount)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = StudentPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = { vm.submit() },
                        enabled = !s.submitting && !insufficientBalance && !deliveryLocationMissing,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (s.submitting) "提交中..." else "提交订单")
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard(title = "就餐方式") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("到店自取", "堂食", "校内配送").forEachIndexed { index, label ->
                            FilterChip(
                                selected = mealIndex == index,
                                onClick = {
                                    mealIndex = index
                                    vm.setDeliveryType(if (index == 2) 1 else 0)
                                },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CanteenLightOrange,
                                    selectedLabelColor = StudentPrimary
                                )
                            )
                        }
                    }
                    Text(
                        text = if (s.deliveryType == 1)
                            "配送单将收取 ¥2 跑腿费，优惠券不抵扣；送达后结算给校园配送员"
                        else
                            "自取 / 堂食单下单后展示取餐码，凭码取餐；堂食暂按自取口径处理",
                        style = MaterialTheme.typography.bodySmall,
                        color = CanteenTextSecondary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            if (s.deliveryType == 1) {
                item {
                    SectionCard(title = "校内送达地点") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("宿舍楼", "图书馆", "教学楼", "自定义").forEach { preset ->
                                FilterChip(
                                    selected = s.locationPreset == preset,
                                    onClick = { vm.setLocationPreset(preset) },
                                    label = { Text(preset) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CanteenLightOrange,
                                        selectedLabelColor = StudentPrimary
                                    )
                                )
                            }
                        }
                        if (s.locationPreset == "自定义") {
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = s.customLocation,
                                onValueChange = { vm.setCustomLocation(it) },
                                label = { Text("输入具体楼栋") },
                                placeholder = { Text("例如：3 号宿舍楼 201") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                isError = deliveryLocationMissing,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (deliveryLocationMissing) {
                            Text(
                                text = "请填写具体送达地点后再提交",
                                style = MaterialTheme.typography.bodySmall,
                                color = CanteenError,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }

            item {
                SectionCard(title = "菜品清单") {
                    if (s.items.isEmpty()) {
                        Text(
                            text = "没有可结算的菜品，请返回购物车重新选择",
                            style = MaterialTheme.typography.bodySmall,
                            color = CanteenTextSecondary
                        )
                    } else {
                        s.items.forEach { item ->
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
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = item.dishName ?: "未命名菜品",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "单价 ¥${formatMoney(item.price)} × ${item.quantity ?: 0}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CanteenTextSecondary
                                    )
                                }
                                Text(
                                    text = "¥${formatMoney((item.price ?: 0.0) * (item.quantity ?: 0))}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StudentPrimary
                                )
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "优惠券") {
                    when {
                        s.deliveryType == 1 -> Text(
                            text = "配送单不抵扣优惠券（跑腿费由配送员结算）",
                            style = MaterialTheme.typography.bodySmall,
                            color = CanteenTextSecondary
                        )
                        s.usableCoupons.isEmpty() -> Text(
                            text = "暂无可用优惠券",
                            style = MaterialTheme.typography.bodySmall,
                            color = CanteenTextSecondary
                        )
                        else -> LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = s.selectedCouponId == null,
                                    onClick = { vm.selectCoupon(null) },
                                    label = { Text("不使用") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CanteenLightOrange,
                                        selectedLabelColor = StudentPrimary
                                    )
                                )
                            }
                            items(s.usableCoupons) { coupon ->
                                FilterChip(
                                    selected = s.selectedCouponId == coupon.id,
                                    onClick = { vm.selectCoupon(coupon.id) },
                                    label = {
                                        Text("${coupon.name ?: "优惠券"} -¥${formatMoney(coupon.amount)}")
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CanteenLightOrange,
                                        selectedLabelColor = StudentPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "费用明细") {
                    FeeRow("菜品金额", "¥${formatMoney(s.dishTotal)}")
                    if (s.deliveryType == 1) {
                        FeeRow("跑腿费（券不抵扣）", "¥${formatMoney(s.deliveryFee)}")
                    }
                    FeeRow(
                        "优惠券",
                        if (s.discount > 0) "-¥${formatMoney(s.discount)}" else "暂无可用"
                    )
                    HorizontalDivider(Modifier.padding(vertical = 6.dp))
                    FeeRow("实付金额", "¥${formatMoney(s.payAmount)}", bold = true, accent = true)
                    Spacer(Modifier.height(8.dp))
                    FeeRow(
                        "当前钱包余额",
                        "¥${formatMoney(s.walletBalance)}",
                        valueColor = if (insufficientBalance) CanteenError else StudentPrimary
                    )
                }
            }

            if (insufficientBalance) {
                item {
                    StudentCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "余额不足，订单暂不能提交",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = CanteenError
                            )
                            Text(
                                text = "当前余额 ¥${formatMoney(s.walletBalance)}，本次需支付 ¥${formatMoney(s.payAmount)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CanteenTextSecondary
                            )
                            Button(
                                onClick = recharge,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.align(Alignment.End)
                            ) { Text("去充值") }
                        }
                    }
                }
            }

            if (s.error != null) {
                item {
                    Text(
                        text = s.error ?: "",
                        color = CanteenError,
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
    StudentCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun FeeRow(
    label: String,
    value: String,
    bold: Boolean = false,
    accent: Boolean = false,
    valueColor: Color = if (accent) StudentPrimary else Color.Unspecified
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = valueColor
        )
    }
}
