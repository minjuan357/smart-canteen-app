package com.smartcanteen.app.feature.student

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.smartcanteen.app.core.model.CartVO
import com.smartcanteen.app.core.model.OrderCreateVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.student.cart.CartScreen
import com.smartcanteen.app.feature.student.menu.MenuScreen
import com.smartcanteen.app.feature.student.order.OrderConfirmScreen
import com.smartcanteen.app.feature.student.order.OrderSuccessScreen
import com.smartcanteen.app.feature.student.orderlist.OrderDetailScreen
import com.smartcanteen.app.feature.student.orderlist.OrderListScreen
import com.smartcanteen.app.feature.student.profile.ComplaintScreen
import com.smartcanteen.app.feature.student.profile.CouponScreen
import com.smartcanteen.app.feature.student.profile.MessageScreen
import com.smartcanteen.app.feature.student.profile.ProfileScreen
import com.smartcanteen.app.feature.student.profile.WalletScreen
import com.smartcanteen.app.theme.RoleTheme

/** 学生端子流程：点餐主页 / 购物车 / 确认订单 / 下单成功 / 订单详情 / 钱包 / 优惠券 / 投诉 / 消息 */
private enum class StudentStep {
    MAIN, CART, CONFIRM, SUCCESS, ORDER_DETAIL, WALLET, COUPON, COMPLAINT, MESSAGE
}

/**
 * 学生端独立外壳：底部导航 + 学生橙主题 + 各 tab 内容。
 * 不修改骨架的 RoleScaffold，避免与负责商家/管理端的同学产生文件冲突。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentScaffold(
    container: AppContainer,
    onLogout: () -> Unit
) {
    RoleTheme(role = "STUDENT") {
        val tabs = listOf("首页", "点餐", "订单", "我的")
        var selected by remember { mutableStateOf(1) } // 默认进「点餐」(B2 菜品浏览)

        var step by remember { mutableStateOf(StudentStep.MAIN) }
        var checkoutItems by remember { mutableStateOf<List<CartVO>>(emptyList()) }
        var placedOrder by remember { mutableStateOf<OrderCreateVO?>(null) }
        var detailOrderId by remember { mutableStateOf<Long?>(null) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(tabs[selected]) },
                    actions = {
                        TextButton(onClick = onLogout) { Text("退出") }
                    }
                )
            },
            bottomBar = {
                if (step == StudentStep.MAIN) {
                    NavigationBar {
                        tabs.forEachIndexed { index, label ->
                            NavigationBarItem(
                                selected = selected == index,
                                onClick = { selected = index },
                                icon = { Text("•") },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when (step) {
                    StudentStep.CART -> CartScreen(
                        container = container,
                        onBack = { step = StudentStep.MAIN },
                        onCheckout = { items ->
                            checkoutItems = items
                            step = StudentStep.CONFIRM
                        }
                    )

                    StudentStep.CONFIRM -> OrderConfirmScreen(
                        container = container,
                        items = checkoutItems,
                        onBack = { step = StudentStep.CART },
                        onSuccess = { order ->
                            placedOrder = order
                            step = StudentStep.SUCCESS
                        }
                    )

                    StudentStep.SUCCESS -> placedOrder?.let { order ->
                        OrderSuccessScreen(
                            order = order,
                            onDone = {
                                placedOrder = null
                                step = StudentStep.MAIN
                                selected = 2 // 下单完成跳到「订单」tab
                            }
                        )
                    }

                    StudentStep.ORDER_DETAIL -> detailOrderId?.let { id ->
                        OrderDetailScreen(
                            container = container,
                            orderId = id,
                            onBack = { step = StudentStep.MAIN }
                        )
                    }

                    StudentStep.WALLET -> WalletScreen(
                        container = container,
                        onBack = { step = StudentStep.MAIN }
                    )

                    StudentStep.COUPON -> CouponScreen(
                        onBack = { step = StudentStep.MAIN }
                    )

                    StudentStep.COMPLAINT -> ComplaintScreen(
                        onBack = { step = StudentStep.MAIN }
                    )

                    StudentStep.MESSAGE -> MessageScreen(
                        onBack = { step = StudentStep.MAIN }
                    )

                    StudentStep.MAIN -> when (selected) {
                        1 -> MenuScreen(
                            container = container,
                            onOpenCart = { step = StudentStep.CART }
                        )
                        0 -> HomeScreen(
                            onGoOrder = { selected = 1 },
                            onGoProfile = { selected = 3 }
                        )
                        2 -> OrderListScreen(
                            container = container,
                            onOpenDetail = { id ->
                                detailOrderId = id
                                step = StudentStep.ORDER_DETAIL
                            }
                        )
                        3 -> ProfileScreen(
                            onOpenWallet = { step = StudentStep.WALLET },
                            onOpenCoupon = { step = StudentStep.COUPON },
                            onOpenComplaint = { step = StudentStep.COMPLAINT },
                            onOpenMessage = { step = StudentStep.MESSAGE }
                        )
                    }
                }
            }
        }
    }
}
