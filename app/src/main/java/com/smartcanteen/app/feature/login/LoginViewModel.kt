package com.smartcanteen.app.feature.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcanteen.app.core.model.LoginRequest
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.core.network.UiResult
import com.smartcanteen.app.core.network.safeApiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 登录页状态（MVVM 中的 ViewModel 层） */
sealed interface LoginUiState {
    object Idle : LoginUiState
    object Loading : LoginUiState
    object Success : LoginUiState
    data class Error(val message: String) : LoginUiState
}

class LoginViewModel(private val container: AppContainer) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun login(username: String, password: String, onSuccess: (role: String) -> Unit) {
        val account = username.trim()
        if (account.isBlank() || password.isBlank()) {
            _uiState.value = LoginUiState.Error("账号或密码不能为空")
            return
        }

        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            when (val result = safeApiCall { container.api.login(LoginRequest(account, password)) }) {
                is UiResult.Success -> {
                    val login = result.data
                    if (login.token.isNullOrBlank()) {
                        _uiState.value = LoginUiState.Error("登录失败：未获取到有效凭证")
                        return@launch
                    }
                    // 保存登录态到 DataStore（对应 Web 端 Pinia + localStorage）
                    container.tokenManager.saveSession(
                        token = login.token,
                        role = login.role.orEmpty(),
                        userId = login.userId ?: 0L,
                        nickname = login.nickname.orEmpty()
                    )
                    _uiState.value = LoginUiState.Success
                    onSuccess(login.role.orEmpty())
                }

                is UiResult.Error -> {
                    _uiState.value = LoginUiState.Error(result.message)
                }

                UiResult.Loading -> Unit
            }
        }
    }
}
