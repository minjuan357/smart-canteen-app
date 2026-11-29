package com.smartcanteen.app.feature.student.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.core.model.CouponVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.student.common.StudentCard
import com.smartcanteen.app.feature.student.common.StudentEmptyState
import com.smartcanteen.app.feature.student.common.StudentError
import com.smartcanteen.app.feature.student.common.StudentLoading
import com.smartcanteen.app.feature.student.common.StudentTopBar
import com.smartcanteen.app.theme.CanteenDisabled
import com.smartcanteen.app.theme.CanteenLightOrange
import com.smartcanteen.app.theme.CanteenSuccess
import com.smartcanteen.app.theme.CanteenTextSecondary
import com.smartcanteen.app.theme.StudentPrimary

/** 优惠券页：数据来自真实接口 /api/coupon/issuing 与 /api/coupon/mine。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CouponScreen(container: AppContainer, onBack: () -> Unit) {
    val vm: CouponViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = CouponViewModel(container) as T
        }
    )
    val state by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var tab by remember { mutableStateOf(0) }
    val tabs = listOf("领券中心", "我的券")
    val shown = if (tab == 0) state.issuing else state.mine

    LaunchedEffect(Unit) { vm.load() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { StudentTopBar(title = "优惠券", onBack = onBack) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(
                selectedTabIndex = tab,
                containerColor = Color.White,
                contentColor = StudentPrimary
            ) {
                tabs.forEachIndexed { index, label ->
                    Tab(
                        selected = tab == index,
                        onClick = { tab = index },
                        text = { Text(label) },
                        selectedContentColor = StudentPrimary,
                        unselectedContentColor = CanteenTextSecondary
                    )
                }
            }

            when {
                state.loading -> StudentLoading(Modifier.fillMaxSize())

                shown.isEmpty() && !state.message.isNullOrBlank() -> StudentError(
                    message = state.message ?: "加载失败",
                    onRetry = { vm.load() },
                    modifier = Modifier.fillMaxSize()
                )

                shown.isEmpty() -> StudentEmptyState(
                    icon = Icons.Filled.ConfirmationNumber,
                    title = if (tab == 0) "暂无可领取优惠券" else "还没有优惠券",
                    description = if (tab == 0) "有新活动时会在这里显示" else "去领券中心看看有哪些优惠",
                    modifier = Modifier.fillMaxSize()
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(shown) { coupon ->
                        CouponTicket(
                            coupon = coupon,
                            isIssuing = tab == 0,
                            onClaim = { coupon.id?.let { vm.claim(it) } }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CouponTicket(
    coupon: CouponVO,
    isIssuing: Boolean,
    onClaim: () -> Unit
) {
    val expired = !isIssuing && coupon.status == 2
    val used = !isIssuing && coupon.used == 1
    val disabled = expired || used
    val statusText = when {
        expired -> "已过期"
        used -> "已使用"
        isIssuing -> "可领取"
        else -> "可使用"
    }
    val statusColor = when {
        disabled -> CanteenDisabled
        isIssuing -> StudentPrimary
        else -> CanteenSuccess
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CanteenLightOrange),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .width(96.dp)
                    .height(112.dp),
                shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp),
                color = if (disabled) CanteenLightOrange else CanteenLightOrange,
                contentColor = if (disabled) CanteenDisabled else StudentPrimary
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "¥${coupon.amount?.toInt() ?: 0}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if ((coupon.threshold ?: 0.0) > 0)
                            "满${coupon.threshold?.toInt()}元可用"
                        else "无门槛",
                        style = MaterialTheme.typography.labelSmall,
                        color = CanteenTextSecondary
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = coupon.name ?: "优惠券",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (disabled) CanteenDisabled else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if ((coupon.threshold ?: 0.0) > 0)
                        "满${coupon.threshold?.toInt()}元可用"
                    else "无使用门槛",
                    style = MaterialTheme.typography.bodySmall,
                    color = CanteenTextSecondary
                )
                Text(
                    text = "有效期至 ${coupon.expireTime?.take(10) ?: "长期"}"
                        + if (isIssuing) " · 库存 ${coupon.stock ?: 0}" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = CanteenTextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor
                    )
                    if (isIssuing) {
                        Button(
                            onClick = onClaim,
                            enabled = (coupon.stock ?: 0) > 0,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(36.dp)
                        ) { Text("领取") }
                    }
                }
            }
        }
    }
}
