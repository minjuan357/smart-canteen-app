package com.smartcanteen.app.feature.student.orderlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcanteen.app.core.model.OrderVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.core.network.UiResult
import com.smartcanteen.app.core.network.safeApiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface OrderDetailUiState {
    object Loading : OrderDetailUiState
    data class Success(val order: OrderVO) : OrderDetailUiState
    data class Error(val message: String) : OrderDetailUiState
}

class OrderDetailViewModel(
    private val container: AppContainer,
    private val orderId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow<OrderDetailUiState>(OrderDetailUiState.Loading)
    val uiState: StateFlow<OrderDetailUiState> = _uiState.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private var _onCancelled: (() -> Unit)? = null
    fun setOnCancelled(cb: () -> Unit) { _onCancelled = cb }

    fun load() {
        viewModelScope.launch {
            _uiState.value = OrderDetailUiState.Loading
            when (val result = safeApiCall { container.api.orderDetail(orderId) }) {
                is UiResult.Success -> _uiState.value = OrderDetailUiState.Success(result.data)
                is UiResult.Error -> _uiState.value = OrderDetailUiState.Error(result.message)
                UiResult.Loading -> Unit
            }
        }
    }

    fun cancel() {
        viewModelScope.launch {
            when (val result = safeApiCall { container.api.orderCancel(orderId) }) {
                is UiResult.Success -> {
                    _actionMessage.value = "取消成功，已发起退款"
                    _onCancelled?.invoke()
                }
                is UiResult.Error -> _actionMessage.value = result.message
                UiResult.Loading -> Unit
            }
        }
    }

    fun clearActionMessage() { _actionMessage.value = null }
}
