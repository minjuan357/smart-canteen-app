package com.smartcanteen.app.feature.merchant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.common.EmptyStateCard
import com.smartcanteen.app.feature.merchant.MerchantRealDataScreen
import com.smartcanteen.app.feature.merchant.board.MerchantKitchenBoardScreen
import com.smartcanteen.app.feature.merchant.dish.MerchantDishScreen
import com.smartcanteen.app.feature.merchant.stats.MerchantSalesScreen
import com.smartcanteen.app.theme.RoleTheme

private val merchantTabs = listOf("看板", "菜品", "统计", "真实接口", "我的")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MerchantScaffold(
    container: AppContainer,
    initialTab: Int = 1,
    onLogout: () -> Unit
) {
    RoleTheme(role = "MERCHANT") {
        var selected by remember(initialTab) {
            mutableIntStateOf(initialTab.coerceIn(merchantTabs.indices))
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("商家端 · ${merchantTabs[selected]}") },
                    actions = {
                        TextButton(onClick = onLogout) {
                            Text("退出")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    merchantTabs.forEachIndexed { index, label ->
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
            when (selected) {
                0 -> MerchantKitchenBoardScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )

                1 -> MerchantDishScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )

                2 -> MerchantSalesScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )

                3 -> MerchantRealDataScreen(
                    container = container,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )

                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    EmptyStateCard(
                        title = "${merchantTabs[selected]}将在下一提交完成",
                        description = "演示数据占位；当前可使用「真实接口」页查看后端菜品。"
                    )
                }
            }
        }
    }
}
