package com.smartcanteen.app.feature.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcanteen.app.core.model.RegisterRequest
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.core.network.UiResult
import com.smartcanteen.app.core.network.safeApiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 注册页状态（与 LoginViewModel 保持一致的 MVVM 写法） */
sealed interface RegisterUiState {
    object Idle : RegisterUiState
    object Loading : RegisterUiState
    object Success : RegisterUiState
    data class Error(val message: String) : RegisterUiState
}

class RegisterViewModel(private val container: AppContainer) : ViewModel() {

    private val _uiState = MutableStateFlow<RegisterUiState>(RegisterUiState.Idle)
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun register(
        username: String,
        password: String,
        confirmPassword: String,
        nickname: String,
        phone: String,
        onSuccess: (role: String) -> Unit
    ) {
        if (username.isBlank() || password.isBlank()) {
            _uiState.value = RegisterUiState.Error("账号和密码不能为空")
            return
        }
        if (password.length < 6) {
            _uiState.value = RegisterUiState.Error("密码至少 6 位")
            return
        }
        if (password != confirmPassword) {
            _uiState.value = RegisterUiState.Error("两次输入的密码不一致")
            return
        }

        viewModelScope.launch {
            _uiState.value = RegisterUiState.Loading
            when (val result = safeApiCall {
                container.api.register(
                    RegisterRequest(
                        username = username.trim(),
                        password = password,
                        nickname = nickname.trim().ifBlank { null },
                        phone = phone.trim().ifBlank { null }
                    )
                )
            }) {
                is UiResult.Success -> {
                    // safeApiCall 已剥掉 ApiEnvelope，这里直接是 LoginResponse（勿重复 .data）
                    val resp = result.data
                    if (resp.token.isNullOrBlank()) {
                        _uiState.value = RegisterUiState.Error("注册成功但未获取到凭证，请返回登录")
                        return@launch
                    }
                    container.tokenManager.saveSession(
                        token = resp.token,
                        role = resp.role.orEmpty(),
                        userId = resp.userId ?: 0L,
                        nickname = resp.nickname.orEmpty()
                    )
                    _uiState.value = RegisterUiState.Success
                    onSuccess(resp.role.orEmpty())
                }

                is UiResult.Error -> {
                    _uiState.value = RegisterUiState.Error(result.message)
                }

                UiResult.Loading -> Unit
            }
        }
    }
}
