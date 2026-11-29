package com.smartcanteen.app.feature.admin.coupons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.feature.common.EmptyStateCard
import com.smartcanteen.app.feature.common.MetricCard
import com.smartcanteen.app.feature.common.SectionHeader
import com.smartcanteen.app.feature.common.StatusPill

@Composable
fun AdminCouponScreen(
    modifier: Modifier = Modifier,
    viewModel: AdminCouponViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = "优惠券管理",
            subtitle = "演示数据 · 创建优惠券并控制学生端是否可领取",
            trailing = {
                Button(onClick = { showCreateDialog = true }) {
                    Text("发放优惠券")
                }
            }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(
                label = "优惠券",
                value = state.coupons.size.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "发放中",
                value = state.activeCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "已领取",
                value = state.claimedQuantity.toString(),
                modifier = Modifier.weight(1f),
                caption = "共 ${state.totalQuantity} 张"
            )
        }

        if (state.coupons.isEmpty()) {
            EmptyStateCard(
                title = "还没有优惠券",
                description = "点击“发放优惠券”创建第一张优惠券"
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.coupons, key = { it.id }) { coupon ->
                    AdminCouponCard(
                        coupon = coupon,
                        onActiveChange = { active ->
                            viewModel.setActive(coupon.id, active)
                        }
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateCouponDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { draft ->
                viewModel.addCoupon(draft)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun AdminCouponCard(
    coupon: AdminCoupon,
    onActiveChange: (Boolean) -> Unit
) {
    val progress = if (coupon.totalQuantity == 0) {
        0f
    } else {
        coupon.claimedQuantity.toFloat() / coupon.totalQuantity
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = coupon.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "满 ¥%.0f 减 ¥%.0f · 有效期至 ${coupon.validUntil}".format(
                            coupon.minSpend,
                            coupon.amountOff
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = if (coupon.active) "发放中" else "已停发",
                    containerColor = if (coupon.active) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    contentColor = if (coupon.active) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Switch(
                    checked = coupon.active,
                    onCheckedChange = onActiveChange
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${coupon.claimedQuantity} / ${coupon.totalQuantity} 张",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "%.0f%%".format(progress * 100),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = CircleShape
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(6.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        )
                )
            }
        }
    }
}

@Composable
private fun CreateCouponDialog(
    onDismiss: () -> Unit,
    onCreate: (AdminCouponDraft) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountOff by remember { mutableStateOf("") }
    var minSpend by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var validUntil by remember { mutableStateOf("2026-12-31") }

    val amount = amountOff.toDoubleOrNull()
    val threshold = minSpend.toDoubleOrNull()
    val total = quantity.toIntOrNull()
    val canCreate = title.isNotBlank() &&
        amount != null &&
        amount > 0 &&
        threshold != null &&
        threshold >= 0 &&
        total != null &&
        total > 0 &&
        validUntil.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("发放优惠券") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("优惠券名称") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = amountOff,
                        onValueChange = { amountOff = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("减免金额") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = minSpend,
                        onValueChange = { minSpend = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("使用门槛") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("发放数量") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = validUntil,
                        onValueChange = { validUntil = it },
                        modifier = Modifier.weight(1.2f),
                        label = { Text("有效期至") },
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val safeAmount = amount
                    val safeThreshold = threshold
                    val safeTotal = total
                    if (safeAmount != null && safeThreshold != null && safeTotal != null) {
                        onCreate(
                            AdminCouponDraft(
                                title = title,
                                amountOff = safeAmount,
                                minSpend = safeThreshold,
                                totalQuantity = safeTotal,
                                validUntil = validUntil
                            )
                        )
                    }
                },
                enabled = canCreate
            ) {
                Text("确认发放")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
