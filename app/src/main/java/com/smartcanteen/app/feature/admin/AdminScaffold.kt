package com.smartcanteen.app.feature.admin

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
import com.smartcanteen.app.feature.admin.dashboard.AdminDashboardScreen
import com.smartcanteen.app.feature.admin.analytics.AdminAnalyticsScreen
import com.smartcanteen.app.feature.admin.profile.AdminProfileScreen
import com.smartcanteen.app.feature.common.EmptyStateCard
import com.smartcanteen.app.theme.RoleTheme

private val adminTabs = listOf("总览", "管理", "统计", "我的")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScaffold(
    initialTab: Int = 0,
    onLogout: () -> Unit
) {
    RoleTheme(role = "ADMIN") {
        var selected by remember(initialTab) {
            mutableIntStateOf(initialTab.coerceIn(adminTabs.indices))
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("管理端 · ${adminTabs[selected]}") },
                    actions = {
                        TextButton(onClick = onLogout) {
                            Text("退出")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    adminTabs.forEachIndexed { index, label ->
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
                0 -> AdminDashboardScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )

                1 -> AdminManagementScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )

                2 -> AdminAnalyticsScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )

                3 -> AdminProfileScreen(
                    onLogout = onLogout,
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
                        title = "${adminTabs[selected]}将在下一提交完成",
                        description = "当前优先完成管理端统计大屏。"
                    )
                }
            }
        }
    }
}
