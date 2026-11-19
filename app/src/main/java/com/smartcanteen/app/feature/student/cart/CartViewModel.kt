package com.smartcanteen.app.feature.student.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcanteen.app.core.model.CartVO
import com.smartcanteen.app.core.model.CartUpdateDTO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.core.network.UiResult
import com.smartcanteen.app.core.network.safeApiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CartUiState {
    object Loading : CartUiState
    data class Success(val items: List<CartVO>, val total: Double) : CartUiState
    data class Error(val message: String) : CartUiState
}

class CartViewModel(private val container: AppContainer) : ViewModel() {

    private val _uiState = MutableStateFlow<CartUiState>(CartUiState.Loading)
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.value = CartUiState.Loading
            when (val result = safeApiCall { container.api.cartList() }) {
                is UiResult.Success -> {
                    val items = result.data
                    val total = items.sumOf { (it.price ?: 0.0) * (it.quantity ?: 0) }
                    _uiState.value = CartUiState.Success(items, total)
                }
                is UiResult.Error -> _uiState.value = CartUiState.Error(result.message)
                UiResult.Loading -> Unit
            }
        }
    }

    /** 改量：dishId 是后端 cartUpdate 的路径参数 */
    fun updateQuantity(dishId: Long, quantity: Int) {
        viewModelScope.launch {
            when (val result = safeApiCall {
                container.api.cartUpdate(dishId, CartUpdateDTO(quantity))
            }) {
                is UiResult.Success -> load()
                is UiResult.Error -> _message.value = result.message
                UiResult.Loading -> Unit
            }
        }
    }

    /** 删除：itemId 是购物车条目 id（CartVO.id），不是 dishId */
    fun remove(itemId: Long) {
        viewModelScope.launch {
            when (val result = safeApiCall { container.api.cartRemove(itemId) }) {
                is UiResult.Success -> load()
                is UiResult.Error -> _message.value = result.message
                UiResult.Loading -> Unit
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
