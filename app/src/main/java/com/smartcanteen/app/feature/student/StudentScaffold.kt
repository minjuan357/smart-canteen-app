package com.smartcanteen.app.feature.student

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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
import com.smartcanteen.app.theme.CanteenCancelled
import com.smartcanteen.app.theme.RoleTheme
import com.smartcanteen.app.theme.StudentPrimary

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
        val navIcons = listOf(
            Icons.Filled.Home,
            Icons.Filled.Restaurant,
            Icons.Filled.ReceiptLong,
            Icons.Filled.Person
        )
        val nickname by container.tokenManager.nicknameFlow.collectAsState(initial = null)
        var selected by remember { mutableStateOf(1) } // 默认进「点餐」(B2 菜品浏览)

        var step by remember { mutableStateOf(StudentStep.MAIN) }
        var walletReturnStep by remember { mutableStateOf(StudentStep.MAIN) }
        var checkoutItems by remember { mutableStateOf<List<CartVO>>(emptyList()) }
        var placedOrder by remember { mutableStateOf<OrderCreateVO?>(null) }
        var detailOrderId by remember { mutableStateOf<Long?>(null) }

        Scaffold(
            topBar = {
                // 子页面有自己的返回标题栏，外层只在主 Tab 显示统一标题和退出入口，避免双层标题。
                if (step == StudentStep.MAIN) {
                    TopAppBar(
                        title = { Text(tabs[selected]) },
                        actions = {
                            TextButton(onClick = onLogout) { Text("退出") }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                }
            },
            bottomBar = {
                if (step == StudentStep.MAIN) {
                    NavigationBar(
                        containerColor = Color.White,
                        contentColor = StudentPrimary
                    ) {
                        tabs.forEachIndexed { index, label ->
                            val active = selected == index
                            NavigationBarItem(
                                selected = active,
                                onClick = { selected = index },
                                icon = {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (active) MaterialTheme.colorScheme.primaryContainer
                                        else Color.Transparent,
                                        contentColor = if (active) StudentPrimary else CanteenCancelled
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(
                                                horizontal = 14.dp,
                                                vertical = 4.dp
                                            )
                                        ) {
                                            androidx.compose.material3.Icon(
                                                navIcons[index],
                                                contentDescription = null
                                            )
                                        }
                                    }
                                },
                                label = { Text(label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = StudentPrimary,
                                    unselectedIconColor = CanteenCancelled,
                                    selectedTextColor = StudentPrimary,
                                    unselectedTextColor = CanteenCancelled,
                                    indicatorColor = Color.Transparent
                                )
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
                        onGoOrder = {
                            step = StudentStep.MAIN
                            selected = 1
                        },
                        onCheckout = { items ->
                            checkoutItems = items
                            step = StudentStep.CONFIRM
                        }
                    )

                    StudentStep.CONFIRM -> OrderConfirmScreen(
                        container = container,
                        items = checkoutItems,
                        onBack = { step = StudentStep.CART },
                        onRecharge = {
                            walletReturnStep = StudentStep.CONFIRM
                            step = StudentStep.WALLET
                        },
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
                            },
                            onContinue = {
                                placedOrder = null
                                step = StudentStep.MAIN
                                selected = 1 // 继续点餐回到菜单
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
                        onBack = {
                            val target = walletReturnStep
                            walletReturnStep = StudentStep.MAIN
                            step = target
                        }
                    )

                    StudentStep.COUPON -> CouponScreen(
                        container = container,
                        onBack = { step = StudentStep.MAIN }
                    )

                    StudentStep.COMPLAINT -> ComplaintScreen(
                        container = container,
                        onBack = { step = StudentStep.MAIN }
                    )

                    StudentStep.MESSAGE -> MessageScreen(
                        container = container,
                        onBack = { step = StudentStep.MAIN }
                    )

                    StudentStep.MAIN -> when (selected) {
                        1 -> MenuScreen(
                            container = container,
                            onOpenCart = { step = StudentStep.CART }
                        )
                        0 -> HomeScreen(
                            container = container,
                            onGoOrder = { selected = 1 },
                            onGoOrders = { selected = 2 },
                            onGoWallet = {
                                walletReturnStep = StudentStep.MAIN
                                step = StudentStep.WALLET
                            },
                            onGoProfile = { selected = 3 }
                        )
                        2 -> OrderListScreen(
                            container = container,
                            onOpenDetail = { id ->
                                detailOrderId = id
                                step = StudentStep.ORDER_DETAIL
                            },
                            onGoOrder = { selected = 1 }
                        )
                        3 -> ProfileScreen(
                            nickname = nickname?.takeIf { it.isNotBlank() } ?: "同学",
                            onOpenWallet = {
                                walletReturnStep = StudentStep.MAIN
                                step = StudentStep.WALLET
                            },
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
