package com.smartcanteen.app.feature.student.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcanteen.app.core.model.ComplaintCreateDTO
import com.smartcanteen.app.core.model.ComplaintVO
import com.smartcanteen.app.core.model.OrderVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.core.network.UiResult
import com.smartcanteen.app.core.network.safeApiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ComplaintUiState(
    val complaints: List<ComplaintVO> = emptyList(),
    /** 可投诉订单：后端要求必须关联本人订单，这里从真实订单接口读取。 */
    val orders: List<OrderVO> = emptyList(),
    val loading: Boolean = true,
    val submitting: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

class ComplaintViewModel(private val container: AppContainer) : ViewModel() {

    private val _uiState = MutableStateFlow(ComplaintUiState())
    val uiState: StateFlow<ComplaintUiState> = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)
            val complaintResult = safeApiCall { container.api.complaintMine() }
            val orderResult = safeApiCall { container.api.orderPage(null, 1, 50) }
            val complaints = if (complaintResult is UiResult.Success) {
                complaintResult.data.orEmpty()
            } else {
                _uiState.value.complaints
            }
            // 已取消订单不能投诉，后端也会校验，这里先过滤避免用户白填。
            val orders = if (orderResult is UiResult.Success) {
                orderResult.data.list.orEmpty().filter { it.status != 2 }
            } else {
                _uiState.value.orders
            }
            val error = listOf<UiResult<*>>(complaintResult, orderResult)
                .filterIsInstance<UiResult.Error>()
                .firstOrNull()?.message
            _uiState.value = _uiState.value.copy(
                complaints = complaints,
                orders = orders,
                loading = false,
                submitting = false,
                error = error
            )
        }
    }

    fun submit(orderId: Long, type: Int, content: String) {
        val text = content.trim()
        if (orderId <= 0 || type !in 1..4 || text.length !in 5..300) {
            _uiState.value = _uiState.value.copy(message = "请选择订单和投诉类型，内容需 5-300 字")
            return
        }
        if (_uiState.value.submitting) return
        _uiState.value = _uiState.value.copy(submitting = true)
        viewModelScope.launch {
            when (val result = safeApiCall {
                container.api.complaintCreate(ComplaintCreateDTO(orderId, type, text))
            }) {
                is UiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        submitting = false,
                        message = "投诉已提交，可在列表查看处理进度"
                    )
                    load()
                }
                is UiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        submitting = false,
                        message = result.message
                    )
                }
                UiResult.Loading -> Unit
            }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}
