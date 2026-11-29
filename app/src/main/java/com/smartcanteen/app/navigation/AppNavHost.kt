package com.smartcanteen.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.admin.AdminScaffold
import com.smartcanteen.app.feature.delivery.RiderScaffold
import com.smartcanteen.app.feature.login.LoginScreen
import com.smartcanteen.app.feature.login.RegisterScreen
import com.smartcanteen.app.feature.merchant.MerchantScaffold
import com.smartcanteen.app.feature.student.StudentScaffold
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

private data class AuthInit(val loggedIn: Boolean, val role: String)

/**
 * 应用导航图：
 *  - 启动时读取 DataStore 中的登录态，决定起点（对应原前端 router 的 beforeEach 守卫）
 *  - 未登录 → 登录 / 注册；已登录 → 按角色进入对应端
 *  - 退出登录 → 清空会话回到登录页
 */
@Composable
fun AppNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    val init by produceState<AuthInit?>(initialValue = null, container) {
        val token = container.tokenManager.getToken()
        val role = container.tokenManager.roleFlow.firstOrNull().orEmpty()
        value = AuthInit(loggedIn = !token.isNullOrBlank(), role = role)
    }

    if (init == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("正在加载...")
        }
        return@AppNavHost
    }

    val auth = init!!
    val startDestination = if (auth.loggedIn) roleDestination(auth.role) else Route.LOGIN

    // 退出登录：清空 DataStore 会话并回到登录页，同时清空返回栈
    val logout: () -> Unit = {
        scope.launch {
            container.tokenManager.clearSession()
            navController.navigate(Route.LOGIN) {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
            }
        }
    }

    // token 失效（HTTP 401）时由网络层发事件：清会话 + 跳登录页（A3 验收项）
    LaunchedEffect(Unit) {
        container.unauthorizedEvents.collectLatest {
            logout()
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Route.LOGIN) {
            LoginScreen(
                container = container,
                onLoginSuccess = { role ->
                    navController.navigate(roleDestination(role)) {
                        popUpTo(Route.LOGIN) { inclusive = true }
                    }
                },
                onNavigateRegister = { navController.navigate(Route.REGISTER) }
            )
        }

        composable(Route.REGISTER) {
            RegisterScreen(
                container = container,
                onRegisterSuccess = { role ->
                    navController.navigate(roleDestination(role)) {
                        popUpTo(Route.LOGIN) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Route.STUDENT) {
            StudentScaffold(container = container, onLogout = logout)
        }

        composable(Route.MERCHANT) {
            MerchantScaffold(container = container, onLogout = logout)
        }

        composable(Route.ADMIN) {
            AdminScaffold(container = container, onLogout = logout)
        }

        composable(Route.RIDER) {
            RiderScaffold(container = container, onLogout = logout)
        }
    }
}
