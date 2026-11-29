package com.smartcanteen.app.feature.student.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcanteen.app.core.model.MessageVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.core.network.UiResult
import com.smartcanteen.app.core.network.safeApiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MessageUiState(
    val messages: List<MessageVO> = emptyList(),
    val unreadCount: Int = 0,
    val loading: Boolean = true,
    val error: String? = null,
    val message: String? = null
)

class MessageViewModel(private val container: AppContainer) : ViewModel() {

    private val _uiState = MutableStateFlow(MessageUiState())
    val uiState: StateFlow<MessageUiState> = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)
            when (val result = safeApiCall { container.api.messagePage(null, 1, 50) }) {
                is UiResult.Success -> {
                    val list = result.data.list.orEmpty()
                    _uiState.value = _uiState.value.copy(
                        messages = list,
                        unreadCount = list.count { it.isRead != 1 },
                        loading = false
                    )
                }
                is UiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        error = result.message
                    )
                }
                UiResult.Loading -> Unit
            }
        }
    }

    fun markRead(id: Long) {
        viewModelScope.launch {
            when (val result = safeApiCall { container.api.messageRead(id) }) {
                is UiResult.Success -> load()
                is UiResult.Error -> _uiState.value = _uiState.value.copy(message = result.message)
                UiResult.Loading -> Unit
            }
        }
    }

    fun markAllRead() {
        viewModelScope.launch {
            when (val result = safeApiCall { container.api.messageReadAll() }) {
                is UiResult.Success -> {
                    _uiState.value = _uiState.value.copy(message = "已全部标记为已读")
                    load()
                }
                is UiResult.Error -> _uiState.value = _uiState.value.copy(message = result.message)
                UiResult.Loading -> Unit
            }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}
