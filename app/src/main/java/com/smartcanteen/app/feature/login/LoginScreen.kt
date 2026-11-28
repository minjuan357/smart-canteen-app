package com.smartcanteen.app.feature.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.common.AccentButton
import com.smartcanteen.app.feature.common.AppStyle
import com.smartcanteen.app.feature.common.CanteenLogoArt

@Composable
fun LoginScreen(
    container: AppContainer,
    onLoginSuccess: (role: String) -> Unit,
    onNavigateRegister: () -> Unit
) {
    // 手动工厂注入 AppContainer（骨架阶段不引入 Hilt，降低构建复杂度）
    val vm: LoginViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LoginViewModel(container) as T
            }
        }
    )

    // 默认填入真实存在的演示账号；原 student1 不在后端用户表中，直接登录必然失败
    var username by remember { mutableStateOf("student") }
    var password by remember { mutableStateOf("123456") }
    val state by vm.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppStyle.CanvasBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(72.dp))

            CanteenLogoArt()

            Spacer(Modifier.height(12.dp))
            Text(
                text = "智慧校园食堂点餐",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "开璐瑶2024110411 · 智慧食堂", // App 标题：姓名+学号
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(36.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("账号") },
                singleLine = true,
                shape = AppStyle.CardShape,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("密码") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = AppStyle.CardShape,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))
            if (state is LoginUiState.Error) {
                Text(
                    text = (state as LoginUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(16.dp))
            AccentButton(
                text = if (state is LoginUiState.Loading) "登录中..." else "登 录",
                onClick = { vm.login(username, password, onLoginSuccess) },
                enabled = state !is LoginUiState.Loading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))
            androidx.compose.material3.TextButton(onClick = onNavigateRegister) {
                Text("还没有账号？去注册")
            }
        }

        // 演示账号提示：极小灰字固定在页面最下方
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "演示账号 student / merchant / admin / rider1，密码 123456",
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = "真机调试请将 AppConfig.BASE_URL 改为电脑局域网 IP",
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center
            )
        }
    }
}
