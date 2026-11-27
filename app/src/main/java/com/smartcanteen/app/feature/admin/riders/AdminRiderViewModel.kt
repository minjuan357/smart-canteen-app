package com.smartcanteen.app.feature.admin.riders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class AdminRiderFilter(val label: String) {
    ALL("全部"),
    ACTIVE("在岗"),
    DISABLED("已停用"),
    DELIVERING("配送中")
}

data class AdminRider(
    val id: Long,
    val name: String,
    val phone: String,
    val active: Boolean,
    val activeOrderCount: Int,
    val deliveredCount: Int,
    val walletBalance: Double
)

data class AdminRiderUiState(
    val riders: List<AdminRider> = emptyList(),
    val query: String = "",
    val filter: AdminRiderFilter = AdminRiderFilter.ALL,
    val totalCount: Int = 0,
    val activeCount: Int = 0,
    val disabledCount: Int = 0,
    val deliveringCount: Int = 0
)

class AdminRiderViewModel : ViewModel() {
    private val source = MutableStateFlow(
        listOf(
            AdminRider(1, "配送员甲", "138****1011", true, 2, 126, 82.0),
            AdminRider(2, "配送员乙", "139****2022", true, 1, 98, 46.0),
            AdminRider(3, "配送员丙", "137****3033", true, 0, 73, 24.0),
            AdminRider(4, "配送员丁", "136****4044", false, 0, 54, 18.0),
            AdminRider(5, "配送员戊", "135****5055", true, 1, 41, 32.0)
        )
    )
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(AdminRiderFilter.ALL)

    val uiState: StateFlow<AdminRiderUiState> = combine(
        source,
        query,
        filter
    ) { riders, keyword, selectedFilter ->
        val normalized = keyword.trim()
        val visibleRiders = riders.filter { rider ->
            val matchesQuery = normalized.isBlank() ||
                rider.name.contains(normalized, ignoreCase = true) ||
                rider.phone.contains(normalized)
            val matchesFilter = when (selectedFilter) {
                AdminRiderFilter.ALL -> true
                AdminRiderFilter.ACTIVE -> rider.active
                AdminRiderFilter.DISABLED -> !rider.active
                AdminRiderFilter.DELIVERING -> rider.activeOrderCount > 0
            }
            matchesQuery && matchesFilter
        }
        AdminRiderUiState(
            riders = visibleRiders,
            query = keyword,
            filter = selectedFilter,
            totalCount = riders.size,
            activeCount = riders.count { it.active },
            disabledCount = riders.count { !it.active },
            deliveringCount = riders.sumOf { it.activeOrderCount }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AdminRiderUiState()
    )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onFilterChange(value: AdminRiderFilter) {
        filter.value = value
    }

    fun setActive(id: Long, active: Boolean) {
        source.update { riders ->
            riders.map { rider ->
                if (rider.id == id) rider.copy(active = active) else rider
            }
        }
    }
}
