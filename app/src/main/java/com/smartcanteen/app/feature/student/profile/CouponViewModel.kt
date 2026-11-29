package com.smartcanteen.app.feature.student.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcanteen.app.core.model.CouponVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.core.network.UiResult
import com.smartcanteen.app.core.network.safeApiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CouponUiState(
    val issuing: List<CouponVO> = emptyList(),
    val mine: List<CouponVO> = emptyList(),
    val loading: Boolean = true,
    val message: String? = null
)

class CouponViewModel(private val container: AppContainer) : ViewModel() {

    private val _uiState = MutableStateFlow(CouponUiState())
    val uiState: StateFlow<CouponUiState> = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true)
            val issuingResult = safeApiCall { container.api.couponIssuing() }
            val mineResult = safeApiCall { container.api.couponMine() }
            val issuing = if (issuingResult is UiResult.Success) {
                issuingResult.data.orEmpty()
            } else {
                _uiState.value.issuing
            }
            val mine = if (mineResult is UiResult.Success) {
                mineResult.data.orEmpty()
            } else {
                _uiState.value.mine
            }
            val error = listOf(issuingResult, mineResult)
                .filterIsInstance<UiResult.Error>()
                .firstOrNull()?.message
            _uiState.value = CouponUiState(
                issuing = issuing,
                mine = mine,
                loading = false,
                message = error ?: _uiState.value.message // 保留领取成功提示，避免被刷新覆盖
            )
        }
    }

    fun claim(id: Long) {
        viewModelScope.launch {
            when (val result = safeApiCall { container.api.couponClaim(id) }) {
                is UiResult.Success -> {
                    _uiState.value = _uiState.value.copy(message = "领取成功")
                    load()
                }
                is UiResult.Error -> {
                    _uiState.value = _uiState.value.copy(message = result.message)
                }
                UiResult.Loading -> Unit
            }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}
