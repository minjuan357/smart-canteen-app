package com.smartcanteen.app.feature.student.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcanteen.app.core.model.CartVO
import com.smartcanteen.app.core.model.OrderCreateDTO
import com.smartcanteen.app.core.model.OrderCreateVO
import com.smartcanteen.app.core.model.OrderItemDTO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.core.network.UiResult
import com.smartcanteen.app.core.network.safeApiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 就餐方式：0 自取 / 1 配送（堂食暂按自取口径处理，待后端确认取值） */
data class ConfirmUiState(
    val items: List<CartVO>,
    val walletBalance: Double = 0.0,
    val deliveryType: Int = 0,
    val locationPreset: String = "宿舍楼",
    val customLocation: String = "",
    val submitting: Boolean = false,
    val error: String? = null,
    val success: OrderCreateVO? = null
) {
    val dishTotal: Double get() = items.sumOf { (it.price ?: 0.0) * (it.quantity ?: 0) }
    val deliveryFee: Double get() = if (deliveryType == 1) 2.0 else 0.0
    val payAmount: Double get() = dishTotal + deliveryFee
    val deliveryLocation: String get() = if (locationPreset == "自定义") customLocation else locationPreset
}

class OrderConfirmViewModel(
    private val container: AppContainer,
    items: List<CartVO>
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConfirmUiState(items = items))
    val uiState: StateFlow<ConfirmUiState> = _uiState.asStateFlow()

    init {
        loadWallet()
    }

    private fun loadWallet() {
        viewModelScope.launch {
            when (val result = safeApiCall { container.api.walletInfo() }) {
                is UiResult.Success -> {
                    _uiState.value = _uiState.value.copy(walletBalance = result.data.balance ?: 0.0)
                }
                is UiResult.Error -> {
                    _uiState.value = _uiState.value.copy(error = "钱包信息加载失败：${result.message}")
                }
                UiResult.Loading -> Unit
            }
        }
    }

    fun setDeliveryType(type: Int) {
        _uiState.value = _uiState.value.copy(deliveryType = type, error = null)
    }

    fun setLocationPreset(preset: String) {
        _uiState.value = _uiState.value.copy(locationPreset = preset, error = null)
    }

    fun setCustomLocation(value: String) {
        _uiState.value = _uiState.value.copy(customLocation = value, error = null)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun submit() {
        val s = _uiState.value
        if (s.items.isEmpty()) {
            _uiState.value = s.copy(error = "购物车为空，无法下单")
            return
        }
        if (s.deliveryType == 1 && s.deliveryLocation.isBlank()) {
            _uiState.value = s.copy(error = "请填写校内送达地点")
            return
        }
        if (s.payAmount > s.walletBalance) {
            _uiState.value = s.copy(
                error = "余额不足：需 ¥${String.format("%.2f", s.payAmount)}，当前 ¥${String.format("%.2f", s.walletBalance)}"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = s.copy(submitting = true, error = null)
            val req = OrderCreateDTO(
                deliveryType = s.deliveryType,
                items = s.items.map { OrderItemDTO(it.dishId ?: 0L, it.quantity ?: 0) },
                couponId = null, // 优惠券接口尚未提供，暂不抵扣
                deliveryLocation = if (s.deliveryType == 1) s.deliveryLocation else null
            )
            when (val result = safeApiCall { container.api.orderCreate(req) }) {
                is UiResult.Success -> {
                    // 下单成功后清空购物车（失败不影响下单结果）
                    safeApiCall { container.api.cartClear() }
                    _uiState.value = s.copy(submitting = false, success = result.data)
                }
                is UiResult.Error -> {
                    _uiState.value = s.copy(submitting = false, error = result.message)
                }
                UiResult.Loading -> Unit
            }
        }
    }
}
