package com.smartcanteen.app.feature.delivery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcanteen.app.core.model.OrderVO
import com.smartcanteen.app.core.model.RiderVO
import com.smartcanteen.app.core.model.WalletVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.core.network.UiResult
import com.smartcanteen.app.core.network.safeApiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 校园配送员端 ViewModel（A6）。
 * 数据全部来自后端真实接口：档案 /api/rider/me、抢单大厅 /api/rider/orders/pending、
 * 我的配送 /api/rider/orders/mine、钱包 /api/wallet。
 */
class RiderViewModel(private val container: AppContainer) : ViewModel() {

    private val _profile = MutableStateFlow<UiResult<RiderVO>>(UiResult.Loading)
    val profile: StateFlow<UiResult<RiderVO>> = _profile.asStateFlow()

    private val _pending = MutableStateFlow<UiResult<List<OrderVO>>>(UiResult.Loading)
    val pending: StateFlow<UiResult<List<OrderVO>>> = _pending.asStateFlow()

    private val _mine = MutableStateFlow<UiResult<List<OrderVO>>>(UiResult.Loading)
    val mine: StateFlow<UiResult<List<OrderVO>>> = _mine.asStateFlow()

    private val _wallet = MutableStateFlow<UiResult<WalletVO>>(UiResult.Loading)
    val wallet: StateFlow<UiResult<WalletVO>> = _wallet.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    /** 正在抢单/送达的订单，用于禁用对应按钮，避免重复点击 */
    private val _busyOrderId = MutableStateFlow<Long?>(null)
    val busyOrderId: StateFlow<Long?> = _busyOrderId.asStateFlow()

    fun loadAll() {
        loadProfile()
        loadPending()
        loadMine()
        loadWallet()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _profile.value = UiResult.Loading
            _profile.value = safeApiCall { container.api.riderMe() }
        }
    }

    fun loadPending() {
        viewModelScope.launch {
            _pending.value = UiResult.Loading
            _pending.value = safeApiCall { container.api.riderPendingOrders() }
        }
    }

    fun loadMine() {
        viewModelScope.launch {
            _mine.value = UiResult.Loading
            _mine.value = safeApiCall { container.api.riderMyOrders() }
        }
    }

    fun loadWallet() {
        viewModelScope.launch {
            _wallet.value = UiResult.Loading
            _wallet.value = safeApiCall { container.api.walletInfo() }
        }
    }

    /** 抢单：后端用 Redisson 锁 + 条件更新保证并发只有一人成功 */
    fun grab(orderId: Long) {
        if (_busyOrderId.value != null) return
        _busyOrderId.value = orderId
        viewModelScope.launch {
            when (val result = safeApiCall { container.api.riderGrab(orderId) }) {
                is UiResult.Success -> {
                    _message.value = "抢单成功，已加入我的配送"
                    loadPending()
                    loadMine()
                }
                is UiResult.Error -> {
                    _message.value = when {
                        result.message.contains("手慢了") -> result.message
                        result.message.contains("已") -> "手慢了，${result.message}"
                        else -> "抢单失败：${result.message}"
                    }
                }
                UiResult.Loading -> Unit
            }
            _busyOrderId.value = null
        }
    }

    /** 确认送达：平台担保的跑腿费结算到配送员校园钱包（流水 type=4） */
    fun deliver(orderId: Long) {
        if (_busyOrderId.value != null) return
        _busyOrderId.value = orderId
        viewModelScope.launch {
            when (val result = safeApiCall { container.api.riderDeliver(orderId) }) {
                is UiResult.Success -> {
                    _message.value = "已确认送达，跑腿费已结算到校园钱包"
                    loadMine()
                    loadWallet()
                }
                is UiResult.Error -> {
                    _message.value = "确认送达失败：${result.message}"
                }
                UiResult.Loading -> Unit
            }
            _busyOrderId.value = null
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
