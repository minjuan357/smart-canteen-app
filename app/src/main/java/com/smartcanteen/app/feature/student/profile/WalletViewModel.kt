package com.smartcanteen.app.feature.student.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcanteen.app.core.model.WalletRecordVO
import com.smartcanteen.app.core.model.WalletTopUpDTO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.core.network.UiResult
import com.smartcanteen.app.core.network.safeApiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface WalletUiState {
    object Loading : WalletUiState
    data class Success(val balance: Double, val records: List<WalletRecordVO>) : WalletUiState
    data class Error(val message: String) : WalletUiState
}

class WalletViewModel(private val container: AppContainer) : ViewModel() {

    private val _uiState = MutableStateFlow<WalletUiState>(WalletUiState.Loading)
    val uiState: StateFlow<WalletUiState> = _uiState.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    /** 充值请求状态，仅用于 UI 防重复点击，不改变余额计算。 */
    private val _recharging = MutableStateFlow(false)
    val recharging: StateFlow<Boolean> = _recharging.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.value = WalletUiState.Loading
            when (val result = safeApiCall { container.api.walletInfo() }) {
                is UiResult.Success -> {
                    val w = result.data
                    _uiState.value = WalletUiState.Success(
                        balance = w.balance ?: 0.0,
                        records = w.records?.list.orEmpty()
                    )
                }
                is UiResult.Error -> _uiState.value = WalletUiState.Error(result.message)
                UiResult.Loading -> Unit
            }
        }
    }

    fun recharge(amount: Double) {
        if (_recharging.value) return
        _recharging.value = true
        viewModelScope.launch {
            when (val result = safeApiCall {
                container.api.walletRecharge(WalletTopUpDTO(amount))
            }) {
                is UiResult.Success -> {
                    _recharging.value = false
                    _message.value = "充值成功 ¥${String.format("%.2f", amount)}"
                    load()
                }
                is UiResult.Error -> {
                    _recharging.value = false
                    _message.value = result.message
                }
                UiResult.Loading -> Unit
            }
        }
    }

    fun clearMessage() { _message.value = null }
}
