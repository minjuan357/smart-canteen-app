package com.smartcanteen.app.feature.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.common.PlaceholderScreen
import com.smartcanteen.app.theme.RoleTheme

/**
 * 四端通用外壳（骨架版）：底部导航 + 角色主题 + 占位内容。
 * 后续各负责人把 PlaceholderScreen 替换成自己的真实页面即可。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleScaffold(
    role: String,
    container: AppContainer,
    onLogout: () -> Unit
) {
    RoleTheme(role = role) {
        val tabs = remember(role) {
            when (role) {
                "STUDENT" -> listOf("首页", "点餐", "订单", "我的")
                "MERCHANT" -> listOf("看板", "菜品", "统计", "我的")
                "ADMIN" -> listOf("总览", "管理", "统计", "我的")
                "RIDER" -> listOf("抢单大厅", "我的配送", "消息", "我的")
                else -> listOf("首页", "我的")
            }
        }
        var selected by remember { mutableStateOf(0) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(tabs.getOrElse(selected) { "首页" }) },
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
                PlaceholderScreen(
                    title = tabs.getOrElse(selected) { "首页" },
                    description = when (role) {
                        "STUDENT" -> "学生端 · 点餐主线开发中（M2）"
                        "MERCHANT" -> "商家端 · 菜品与核销开发中（M3）"
                        "ADMIN" -> "管理端 · 统计与审核开发中（M4）"
                        "RIDER" -> "校园配送员端（勤工助学）· 抢单大厅 / 跑腿费结算开发中（M4）"
                        else -> "模块开发中"
                    }
                )
            }
        }
    }
}
