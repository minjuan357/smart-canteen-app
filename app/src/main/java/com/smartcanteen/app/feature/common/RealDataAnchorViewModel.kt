package com.smartcanteen.app.feature.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcanteen.app.core.network.UiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RealDataUiState<T>(
    val items: List<T> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null
)

/**
 * 真实接口锚点页共用的极简状态容器。
 * 只负责把一次 GET 调用映射成列表状态，不改动任何业务 ViewModel 或金额规则。
 */
class RealDataAnchorViewModel<T>(
    private val loader: suspend () -> UiResult<List<T>>
) : ViewModel() {

    private val _uiState = MutableStateFlow(RealDataUiState<T>())
    val uiState: StateFlow<RealDataUiState<T>> = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)
            when (val result = loader()) {
                is UiResult.Success -> _uiState.value = RealDataUiState(
                    items = result.data,
                    loading = false
                )
                is UiResult.Error -> _uiState.value = _uiState.value.copy(
                    loading = false,
                    error = result.message
                )
                UiResult.Loading -> Unit
            }
        }
    }
}
