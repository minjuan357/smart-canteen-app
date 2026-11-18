package com.smartcanteen.app.feature.login

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.core.network.AppContainer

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

    var username by remember { mutableStateOf("student1") }
    var password by remember { mutableStateOf("123456") }
    val state by vm.uiState.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "智慧校园食堂点餐",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "开璐瑶2024110411", // App 标题：姓名+学号
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(32.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("账号") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("密码") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = { vm.login(username, password, onLoginSuccess) },
                enabled = state !is LoginUiState.Loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state is LoginUiState.Loading) "登录中..." else "登录")
            }

            TextButton(onClick = onNavigateRegister) {
                Text("还没有账号？去注册")
            }

            if (state is LoginUiState.Error) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = (state as LoginUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
