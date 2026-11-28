package com.smartcanteen.app.feature.delivery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.common.AppStyle
import com.smartcanteen.app.feature.common.RoleBadge
import com.smartcanteen.app.theme.RoleTheme

/**
 * 校园配送员端外壳（A6）：
 * 抢单大厅 / 我的配送 / 消息 / 我的，数据全部走后端真实接口。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiderScaffold(
    container: AppContainer,
    onLogout: () -> Unit
) {
    val vm: RiderViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = RiderViewModel(container) as T
        }
    )
    val message by vm.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    RoleTheme(role = "RIDER") {
        val tabs = listOf("抢单大厅", "我的配送", "消息", "我的")
        var selected by remember { mutableIntStateOf(0) }

        LaunchedEffect(Unit) { vm.loadAll() }
        LaunchedEffect(message) {
            message?.let {
                snackbarHostState.showSnackbar(it)
                vm.clearMessage()
            }
        }

        Scaffold(
            containerColor = AppStyle.CanvasBackground,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text("校园配送员 · ${tabs[selected]}") },
                    actions = {
                        RoleBadge("勤工助学", modifier = Modifier.padding(end = 4.dp))
                        TextButton(onClick = onLogout) { Text("退出") }
                    }
                )
            },
            bottomBar = {
                Column {
                    // 分割线必须放在 NavigationBar 外部：NavigationBar 用 weight 分配子项宽度，
                    // 塞一个 fillMaxWidth 的 Box 进去会把四个 Tab 挤成 0 宽。
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(AppStyle.Divider)
                    )
                    NavigationBar(
                        containerColor = Color.White,
                        tonalElevation = 0.dp
                    ) {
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
            val screenModifier = Modifier
                .fillMaxSize()
                .background(AppStyle.CanvasBackground)
                .padding(padding)
            when (selected) {
                0 -> RiderPendingScreen(vm = vm, modifier = screenModifier)
                1 -> RiderMineScreen(vm = vm, modifier = screenModifier)
                2 -> RiderMessageScreen(modifier = screenModifier)
                3 -> RiderProfileScreen(vm = vm, modifier = screenModifier)
            }
        }
    }
}
