package com.smartcanteen.app.feature.merchant.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

enum class SalesRange(val label: String) {
    LAST_7_DAYS("近 7 天"),
    LAST_30_DAYS("近 30 天")
}

data class DailySalesPoint(
    val label: String,
    val amount: Double,
    val orderCount: Int
)

data class DishSalesRank(
    val name: String,
    val soldCount: Int
)

data class MerchantSalesUiState(
    val range: SalesRange = SalesRange.LAST_7_DAYS,
    val revenue: Double = 0.0,
    val orderCount: Int = 0,
    val averageOrderValue: Double = 0.0,
    val trend: List<DailySalesPoint> = emptyList(),
    val ranking: List<DishSalesRank> = emptyList()
)

class MerchantSalesViewModel : ViewModel() {
    private val range = MutableStateFlow(SalesRange.LAST_7_DAYS)

    val uiState: StateFlow<MerchantSalesUiState> = range
        .map(::buildDemoState)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MerchantSalesUiState()
        )

    fun onRangeChange(value: SalesRange) {
        range.value = value
    }

    private fun buildDemoState(selectedRange: SalesRange): MerchantSalesUiState {
        val trend = when (selectedRange) {
            SalesRange.LAST_7_DAYS -> listOf(
                DailySalesPoint("11/18", 980.0, 54),
                DailySalesPoint("11/19", 1120.0, 61),
                DailySalesPoint("11/20", 860.0, 48),
                DailySalesPoint("11/21", 1450.0, 76),
                DailySalesPoint("11/22", 1320.0, 69),
                DailySalesPoint("11/23", 1610.0, 84),
                DailySalesPoint("今天", 1286.5, 72)
            )
            SalesRange.LAST_30_DAYS -> listOf(
                DailySalesPoint("11/01", 5600.0, 298),
                DailySalesPoint("11/05", 6420.0, 336),
                DailySalesPoint("11/09", 5980.0, 311),
                DailySalesPoint("11/13", 7350.0, 382),
                DailySalesPoint("11/17", 6810.0, 355),
                DailySalesPoint("11/21", 8920.0, 449),
                DailySalesPoint("今天", 1286.5, 72)
            )
        }
        val orderCount = trend.sumOf { it.orderCount }
        val revenue = trend.sumOf { it.amount }
        return MerchantSalesUiState(
            range = selectedRange,
            revenue = revenue,
            orderCount = orderCount,
            averageOrderValue = if (orderCount == 0) 0.0 else revenue / orderCount,
            trend = trend,
            ranking = listOf(
                DishSalesRank("宫保鸡丁盖饭", 386),
                DishSalesRank("冰镇酸梅汤", 352),
                DishSalesRank("香辣鸡腿", 298),
                DishSalesRank("番茄牛腩饭", 241),
                DishSalesRank("黄金鸡块", 187)
            )
        )
    }
}
