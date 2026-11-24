package com.smartcanteen.app.feature.admin.coupons

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class AdminCoupon(
    val id: Long,
    val title: String,
    val amountOff: Double,
    val minSpend: Double,
    val totalQuantity: Int,
    val claimedQuantity: Int,
    val validUntil: String,
    val active: Boolean
)

data class AdminCouponDraft(
    val title: String,
    val amountOff: Double,
    val minSpend: Double,
    val totalQuantity: Int,
    val validUntil: String
)

data class AdminCouponUiState(
    val coupons: List<AdminCoupon> = emptyList(),
    val activeCount: Int = 0,
    val totalQuantity: Int = 0,
    val claimedQuantity: Int = 0
)

class AdminCouponViewModel : ViewModel() {
    private val source = MutableStateFlow(
        listOf(
            AdminCoupon(
                id = 1,
                title = "新用户满减券",
                amountOff = 5.0,
                minSpend = 20.0,
                totalQuantity = 500,
                claimedQuantity = 312,
                validUntil = "2026-12-31",
                active = true
            ),
            AdminCoupon(
                id = 2,
                title = "午餐时段券",
                amountOff = 3.0,
                minSpend = 30.0,
                totalQuantity = 300,
                claimedQuantity = 128,
                validUntil = "2026-12-15",
                active = true
            ),
            AdminCoupon(
                id = 3,
                title = "周末食堂券",
                amountOff = 8.0,
                minSpend = 50.0,
                totalQuantity = 200,
                claimedQuantity = 200,
                validUntil = "2026-11-30",
                active = false
            ),
            AdminCoupon(
                id = 4,
                title = "校园轻食券",
                amountOff = 2.0,
                minSpend = 15.0,
                totalQuantity = 400,
                claimedQuantity = 76,
                validUntil = "2026-12-20",
                active = true
            )
        )
    )

    val uiState: StateFlow<AdminCouponUiState> = source
        .map { coupons ->
            AdminCouponUiState(
                coupons = coupons,
                activeCount = coupons.count { it.active },
                totalQuantity = coupons.sumOf { it.totalQuantity },
                claimedQuantity = coupons.sumOf { it.claimedQuantity }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AdminCouponUiState()
        )

    fun addCoupon(draft: AdminCouponDraft) {
        source.update { coupons ->
            val id = (coupons.maxOfOrNull { it.id } ?: 0L) + 1L
            coupons + AdminCoupon(
                id = id,
                title = draft.title.trim(),
                amountOff = draft.amountOff,
                minSpend = draft.minSpend,
                totalQuantity = draft.totalQuantity,
                claimedQuantity = 0,
                validUntil = draft.validUntil.trim(),
                active = true
            )
        }
    }

    fun setActive(id: Long, active: Boolean) {
        source.update { coupons ->
            coupons.map { coupon ->
                if (coupon.id == id) coupon.copy(active = active) else coupon
            }
        }
    }
}
