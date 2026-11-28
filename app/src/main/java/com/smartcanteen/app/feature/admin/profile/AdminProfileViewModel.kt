package com.smartcanteen.app.feature.admin.profile

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AdminProfileUiState(
    val displayName: String = "开璐瑶",
    val username: String = "admin",
    val roleLabel: String = "平台管理员",
    val phone: String = "138****2024",
    val lastLogin: String = "今天 08:42 · Android 模拟器",
    val reviewedStalls: Int = 26,
    val handledComplaints: Int = 18,
    val operationCount: Int = 64,
    val notificationsEnabled: Boolean = true
)

class AdminProfileViewModel : ViewModel() {
    private val state = MutableStateFlow(AdminProfileUiState())
    val uiState: StateFlow<AdminProfileUiState> = state.asStateFlow()

    fun setNotificationsEnabled(enabled: Boolean) {
        state.update { it.copy(notificationsEnabled = enabled) }
    }
}
