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

/** 状态筛选：null 全部 / 0 待处理 / 1 已完成 / 2 已取消 */
sealed interface OrderListUiState {
    object Loading : OrderListUiState
    data class Success(val orders: List<OrderVO>) : OrderListUiState
    data class Error(val message: String) : OrderListUiState
}

class OrderListViewModel(private val container: AppContainer) : ViewModel() {

    private val _uiState = MutableStateFlow<OrderListUiState>(OrderListUiState.Loading)
    val uiState: StateFlow<OrderListUiState> = _uiState.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    var currentStatus: Int? = null
        private set

    fun load(status: Int? = currentStatus) {
        currentStatus = status
        viewModelScope.launch {
            _uiState.value = OrderListUiState.Loading
            when (val result = safeApiCall {
                container.api.orderPage(status = status, pageNum = 1, pageSize = 50)
            }) {
                is UiResult.Success -> {
                    _uiState.value = OrderListUiState.Success(result.data.list.orEmpty())
                }
                is UiResult.Error -> _uiState.value = OrderListUiState.Error(result.message)
                UiResult.Loading -> Unit
            }
        }
    }

    /** 取消订单：仅待处理(status=0)可取消 */
    fun cancel(orderId: Long) {
        viewModelScope.launch {
            when (val result = safeApiCall { container.api.orderCancel(orderId) }) {
                is UiResult.Success -> {
                    _actionMessage.value = "取消成功，已发起退款"
                    load()
                }
                is UiResult.Error -> _actionMessage.value = result.message
                UiResult.Loading -> Unit
            }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }
}
