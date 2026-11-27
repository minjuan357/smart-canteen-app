package com.smartcanteen.app.feature.admin.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class AdminLogType(val label: String) {
    AUDIT("审核"),
    USER("账号"),
    DELIVERY("配送"),
    SYSTEM("系统")
}

enum class AdminLogFilter(val label: String) {
    ALL("全部"),
    AUDIT("审核"),
    USER("账号"),
    DELIVERY("配送"),
    RISK("风险操作")
}

data class AdminLogEntry(
    val id: Long,
    val operator: String,
    val action: String,
    val target: String,
    val time: String,
    val type: AdminLogType,
    val risky: Boolean = false
)

data class AdminLogUiState(
    val logs: List<AdminLogEntry> = emptyList(),
    val query: String = "",
    val filter: AdminLogFilter = AdminLogFilter.ALL,
    val totalCount: Int = 0,
    val todayCount: Int = 0,
    val riskyCount: Int = 0
)

class AdminLogViewModel : ViewModel() {
    private val source = MutableStateFlow(
        listOf(
            AdminLogEntry(
                1, "管理员 K", "审核通过档口", "一食堂 · 早餐铺", "今天 11:26", AdminLogType.AUDIT
            ),
            AdminLogEntry(
                2, "管理员 K", "停用用户账号", "merchant2 / 二食堂商家", "今天 11:08", AdminLogType.USER, true
            ),
            AdminLogEntry(
                3, "管理员 K", "兜底指派配送员", "DL202611240201 → 配送员甲", "今天 10:52", AdminLogType.DELIVERY
            ),
            AdminLogEntry(
                4, "管理员 K", "确认配送送达", "DL202611240206", "今天 10:31", AdminLogType.DELIVERY
            ),
            AdminLogEntry(
                5, "系统任务", "自动结算跑腿费", "配送员戊 +¥2.00", "今天 10:31", AdminLogType.SYSTEM
            ),
            AdminLogEntry(
                6, "管理员 K", "驳回档口申请", "临时摊位 · 奶茶", "昨天 16:18", AdminLogType.AUDIT
            ),
            AdminLogEntry(
                7, "管理员 K", "启用配送员账号", "配送员丁", "昨天 14:03", AdminLogType.USER
            ),
            AdminLogEntry(
                8, "系统任务", "异常登录告警", "账号 merchant2 连续失败 5 次", "昨天 13:21", AdminLogType.SYSTEM, true
            )
        )
    )
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(AdminLogFilter.ALL)

    val uiState: StateFlow<AdminLogUiState> = combine(
        source,
        query,
        filter
    ) { logs, keyword, selectedFilter ->
        val normalized = keyword.trim()
        val visibleLogs = logs.filter { log ->
            val matchesQuery = normalized.isBlank() ||
                log.operator.contains(normalized, ignoreCase = true) ||
                log.action.contains(normalized, ignoreCase = true) ||
                log.target.contains(normalized, ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                AdminLogFilter.ALL -> true
                AdminLogFilter.AUDIT -> log.type == AdminLogType.AUDIT
                AdminLogFilter.USER -> log.type == AdminLogType.USER
                AdminLogFilter.DELIVERY -> log.type == AdminLogType.DELIVERY
                AdminLogFilter.RISK -> log.risky
            }
            matchesQuery && matchesFilter
        }
        AdminLogUiState(
            logs = visibleLogs,
            query = keyword,
            filter = selectedFilter,
            totalCount = logs.size,
            todayCount = logs.count { it.time.startsWith("今天") },
            riskyCount = logs.count { it.risky }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AdminLogUiState()
    )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onFilterChange(value: AdminLogFilter) {
        filter.value = value
    }
}
