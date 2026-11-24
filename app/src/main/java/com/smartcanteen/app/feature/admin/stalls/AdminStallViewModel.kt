package com.smartcanteen.app.feature.admin.stalls

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class StallReviewStatus(val label: String) {
    PENDING("待审核"),
    APPROVED("已通过"),
    REJECTED("已驳回")
}

enum class StallReviewFilter(val label: String) {
    ALL("全部"),
    PENDING("待审核"),
    APPROVED("已通过"),
    REJECTED("已驳回")
}

data class AdminStall(
    val id: Long,
    val name: String,
    val owner: String,
    val location: String,
    val submittedAt: String,
    val status: StallReviewStatus,
    val rejectionReason: String? = null
)

data class StallReviewUiState(
    val stalls: List<AdminStall> = emptyList(),
    val filter: StallReviewFilter = StallReviewFilter.PENDING,
    val pendingCount: Int = 0,
    val approvedCount: Int = 0,
    val rejectedCount: Int = 0
)

class AdminStallViewModel : ViewModel() {
    private val source = MutableStateFlow(
        listOf(
            AdminStall(
                id = 1,
                name = "一食堂 · 风味小吃",
                owner = "张师傅",
                location = "一食堂 2 楼 08 号",
                submittedAt = "今天 10:24",
                status = StallReviewStatus.PENDING
            ),
            AdminStall(
                id = 2,
                name = "二食堂 · 轻食窗口",
                owner = "刘女士",
                location = "二食堂 1 楼 12 号",
                submittedAt = "今天 09:16",
                status = StallReviewStatus.PENDING
            ),
            AdminStall(
                id = 3,
                name = "三食堂 · 川味档口",
                owner = "王先生",
                location = "三食堂 1 楼 03 号",
                submittedAt = "昨天 16:40",
                status = StallReviewStatus.PENDING
            ),
            AdminStall(
                id = 4,
                name = "一食堂 · 早餐铺",
                owner = "陈女士",
                location = "一食堂 1 楼 01 号",
                submittedAt = "昨天 11:08",
                status = StallReviewStatus.APPROVED
            ),
            AdminStall(
                id = 5,
                name = "临时摊位 · 奶茶",
                owner = "赵先生",
                location = "未填写固定档口",
                submittedAt = "2 天前",
                status = StallReviewStatus.REJECTED,
                rejectionReason = "缺少固定经营位置"
            )
        )
    )
    private val filter = MutableStateFlow(StallReviewFilter.PENDING)

    val uiState: StateFlow<StallReviewUiState> = combine(
        source,
        filter
    ) { stalls, selectedFilter ->
        val visibleStalls = when (selectedFilter) {
            StallReviewFilter.ALL -> stalls
            StallReviewFilter.PENDING -> stalls.filter {
                it.status == StallReviewStatus.PENDING
            }
            StallReviewFilter.APPROVED -> stalls.filter {
                it.status == StallReviewStatus.APPROVED
            }
            StallReviewFilter.REJECTED -> stalls.filter {
                it.status == StallReviewStatus.REJECTED
            }
        }
        StallReviewUiState(
            stalls = visibleStalls,
            filter = selectedFilter,
            pendingCount = stalls.count { it.status == StallReviewStatus.PENDING },
            approvedCount = stalls.count { it.status == StallReviewStatus.APPROVED },
            rejectedCount = stalls.count { it.status == StallReviewStatus.REJECTED }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StallReviewUiState()
    )

    fun onFilterChange(value: StallReviewFilter) {
        filter.value = value
    }

    fun approve(id: Long) {
        review(id, StallReviewStatus.APPROVED, null)
    }

    fun reject(id: Long, reason: String) {
        review(id, StallReviewStatus.REJECTED, reason.trim())
    }

    private fun review(id: Long, status: StallReviewStatus, reason: String?) {
        source.update { stalls ->
            stalls.map { stall ->
                if (stall.id == id) {
                    stall.copy(status = status, rejectionReason = reason)
                } else {
                    stall
                }
            }
        }
    }
}
