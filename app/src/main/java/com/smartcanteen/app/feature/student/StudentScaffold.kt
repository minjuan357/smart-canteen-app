package com.smartcanteen.app.feature.student

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.common.PlaceholderScreen
import com.smartcanteen.app.feature.student.menu.MenuScreen
import com.smartcanteen.app.theme.RoleTheme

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
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when (selected) {
                    1 -> MenuScreen(container = container)
                    0 -> PlaceholderScreen("首页", "学生首页开发中")
                    2 -> PlaceholderScreen("订单", "订单列表 / 评价开发中（B4）")
                    3 -> PlaceholderScreen("我的", "钱包 / 优惠券开发中（B5）")
                }
            }
        }
    }
}
