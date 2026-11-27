package com.smartcanteen.app.feature.admin.complaints

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class ComplaintStatus(val label: String) {
    PENDING("待处理"),
    PROCESSING("处理中"),
    RESOLVED("已解决")
}

enum class ComplaintPriority(val label: String) {
    NORMAL("普通"),
    HIGH("高优先级")
}

enum class ComplaintFilter(val label: String) {
    ALL("全部"),
    PENDING("待处理"),
    PROCESSING("处理中"),
    RESOLVED("已解决")
}

data class AdminComplaint(
    val id: Long,
    val studentName: String,
    val category: String,
    val content: String,
    val createdAt: String,
    val status: ComplaintStatus,
    val priority: ComplaintPriority
)

data class ComplaintUiState(
    val complaints: List<AdminComplaint> = emptyList(),
    val query: String = "",
    val filter: ComplaintFilter = ComplaintFilter.ALL,
    val totalCount: Int = 0,
    val pendingCount: Int = 0,
    val highPriorityCount: Int = 0,
    val resolvedCount: Int = 0
)

class AdminComplaintViewModel : ViewModel() {
    private val source = MutableStateFlow(
        listOf(
            AdminComplaint(
                1,
                "李同学",
                "出餐超时",
                "点餐后等待超过 30 分钟，到店仍未完成出餐。",
                "今天 12:28",
                ComplaintStatus.PENDING,
                ComplaintPriority.HIGH
            ),
            AdminComplaint(
                2,
                "王同学",
                "菜品异物",
                "餐品中发现不明异物，希望商家核查后处理。",
                "今天 11:46",
                ComplaintStatus.PENDING,
                ComplaintPriority.HIGH
            ),
            AdminComplaint(
                3,
                "陈同学",
                "配送超时",
                "配送订单延迟送达，配送员没有及时更新状态。",
                "今天 10:32",
                ComplaintStatus.PROCESSING,
                ComplaintPriority.NORMAL
            ),
            AdminComplaint(
                4,
                "赵同学",
                "退款问题",
                "订单取消后仍未看到退款到账。",
                "昨天 17:15",
                ComplaintStatus.PROCESSING,
                ComplaintPriority.HIGH
            ),
            AdminComplaint(
                5,
                "周同学",
                "服务态度",
                "档口工作人员沟通态度较差。",
                "昨天 14:02",
                ComplaintStatus.RESOLVED,
                ComplaintPriority.NORMAL
            )
        )
    )
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(ComplaintFilter.ALL)

    val uiState: StateFlow<ComplaintUiState> = combine(
        source,
        query,
        filter
    ) { complaints, keyword, selectedFilter ->
        val normalized = keyword.trim()
        val visibleComplaints = complaints.filter { complaint ->
            val matchesQuery = normalized.isBlank() ||
                complaint.studentName.contains(normalized, ignoreCase = true) ||
                complaint.category.contains(normalized, ignoreCase = true) ||
                complaint.content.contains(normalized, ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                ComplaintFilter.ALL -> true
                ComplaintFilter.PENDING -> complaint.status == ComplaintStatus.PENDING
                ComplaintFilter.PROCESSING -> complaint.status == ComplaintStatus.PROCESSING
                ComplaintFilter.RESOLVED -> complaint.status == ComplaintStatus.RESOLVED
            }
            matchesQuery && matchesFilter
        }
        ComplaintUiState(
            complaints = visibleComplaints,
            query = keyword,
            filter = selectedFilter,
            totalCount = complaints.size,
            pendingCount = complaints.count { it.status == ComplaintStatus.PENDING },
            highPriorityCount = complaints.count { it.priority == ComplaintPriority.HIGH },
            resolvedCount = complaints.count { it.status == ComplaintStatus.RESOLVED }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ComplaintUiState()
    )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onFilterChange(value: ComplaintFilter) {
        filter.value = value
    }

    fun escalate(id: Long) {
        source.update { complaints ->
            complaints.map { complaint ->
                if (complaint.id == id && complaint.status == ComplaintStatus.PENDING) {
                    complaint.copy(
                        status = ComplaintStatus.PROCESSING,
                        priority = ComplaintPriority.HIGH
                    )
                } else {
                    complaint
                }
            }
        }
    }

    fun resolve(id: Long) {
        source.update { complaints ->
            complaints.map { complaint ->
                if (complaint.id == id) {
                    complaint.copy(status = ComplaintStatus.RESOLVED)
                } else {
                    complaint
                }
            }
        }
    }
}
