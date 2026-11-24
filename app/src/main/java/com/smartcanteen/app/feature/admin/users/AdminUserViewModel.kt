package com.smartcanteen.app.feature.admin.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class AdminUserRole(val label: String) {
    STUDENT("学生"),
    MERCHANT("商家"),
    RIDER("校园配送员"),
    ADMIN("管理员")
}

enum class AdminUserFilter(val label: String) {
    ALL("全部"),
    STUDENT("学生"),
    MERCHANT("商家"),
    RIDER("配送员"),
    DISABLED("已禁用")
}

data class AdminUser(
    val id: Long,
    val username: String,
    val nickname: String,
    val phone: String,
    val role: AdminUserRole,
    val enabled: Boolean,
    val lastActive: String
)

data class AdminUserUiState(
    val users: List<AdminUser> = emptyList(),
    val query: String = "",
    val filter: AdminUserFilter = AdminUserFilter.ALL,
    val totalCount: Int = 0,
    val enabledCount: Int = 0,
    val disabledCount: Int = 0
)

class AdminUserViewModel : ViewModel() {
    private val source = MutableStateFlow(
        listOf(
            AdminUser(1, "student", "李同学", "138****1201", AdminUserRole.STUDENT, true, "2 分钟前"),
            AdminUser(2, "student2", "王同学", "139****3308", AdminUserRole.STUDENT, true, "15 分钟前"),
            AdminUser(3, "merchant", "一食堂商家", "137****9021", AdminUserRole.MERCHANT, true, "刚刚"),
            AdminUser(4, "merchant2", "二食堂商家", "136****7412", AdminUserRole.MERCHANT, false, "3 天前"),
            AdminUser(5, "rider1", "校园配送员甲", "135****6688", AdminUserRole.RIDER, true, "8 分钟前"),
            AdminUser(6, "admin", "平台管理员", "133****2200", AdminUserRole.ADMIN, true, "刚刚")
        )
    )
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(AdminUserFilter.ALL)

    val uiState: StateFlow<AdminUserUiState> = combine(
        source,
        query,
        filter
    ) { users, keyword, selectedFilter ->
        val normalized = keyword.trim()
        val visibleUsers = users.filter { user ->
            val matchesQuery = normalized.isBlank() ||
                user.nickname.contains(normalized, ignoreCase = true) ||
                user.username.contains(normalized, ignoreCase = true) ||
                user.phone.contains(normalized)
            val matchesFilter = when (selectedFilter) {
                AdminUserFilter.ALL -> true
                AdminUserFilter.STUDENT -> user.role == AdminUserRole.STUDENT
                AdminUserFilter.MERCHANT -> user.role == AdminUserRole.MERCHANT
                AdminUserFilter.RIDER -> user.role == AdminUserRole.RIDER
                AdminUserFilter.DISABLED -> !user.enabled
            }
            matchesQuery && matchesFilter
        }
        AdminUserUiState(
            users = visibleUsers,
            query = keyword,
            filter = selectedFilter,
            totalCount = users.size,
            enabledCount = users.count { it.enabled },
            disabledCount = users.count { !it.enabled }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AdminUserUiState()
    )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onFilterChange(value: AdminUserFilter) {
        filter.value = value
    }

    fun setEnabled(id: Long, enabled: Boolean) {
        source.update { users ->
            users.map { user ->
                if (user.id == id) user.copy(enabled = enabled) else user
            }
        }
    }
}
