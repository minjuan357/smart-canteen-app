package com.smartcanteen.app.feature.admin.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

enum class AnalyticsRange(val label: String) {
    LAST_7_DAYS("近 7 天"),
    LAST_30_DAYS("近 30 天")
}

data class GmvPoint(
    val label: String,
    val amount: Double
)

data class CategoryRevenue(
    val name: String,
    val amount: Double,
    val ratio: Float
)

data class PaymentShare(
    val name: String,
    val ratio: Float
)

data class StallRevenue(
    val name: String,
    val amount: Double,
    val orderCount: Int
)

data class RiskMetric(
    val label: String,
    val value: String,
    val healthy: Boolean
)

data class AdminAnalyticsUiState(
    val range: AnalyticsRange = AnalyticsRange.LAST_7_DAYS,
    val gmv: Double = 0.0,
    val orderCount: Int = 0,
    val averageOrderValue: Double = 0.0,
    val newUsers: Int = 0,
    val trend: List<GmvPoint> = emptyList(),
    val categories: List<CategoryRevenue> = emptyList(),
    val payments: List<PaymentShare> = emptyList(),
    val stalls: List<StallRevenue> = emptyList(),
    val risks: List<RiskMetric> = emptyList()
)

class AdminAnalyticsViewModel : ViewModel() {
    private val range = MutableStateFlow(AnalyticsRange.LAST_7_DAYS)

    val uiState: StateFlow<AdminAnalyticsUiState> = range
        .map(::buildDemoState)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AdminAnalyticsUiState()
        )

    fun onRangeChange(value: AnalyticsRange) {
        range.value = value
    }

    private fun buildDemoState(selectedRange: AnalyticsRange): AdminAnalyticsUiState {
        val trend = when (selectedRange) {
            AnalyticsRange.LAST_7_DAYS -> listOf(
                GmvPoint("11/18", 6720.0),
                GmvPoint("11/19", 7480.0),
                GmvPoint("11/20", 6120.0),
                GmvPoint("11/21", 8640.0),
                GmvPoint("11/22", 7960.0),
                GmvPoint("11/23", 9320.0),
                GmvPoint("今天", 28640.0)
            )
            AnalyticsRange.LAST_30_DAYS -> listOf(
                GmvPoint("11/01", 16800.0),
                GmvPoint("11/05", 19200.0),
                GmvPoint("11/09", 18400.0),
                GmvPoint("11/13", 21600.0),
                GmvPoint("11/17", 20400.0),
                GmvPoint("11/21", 24800.0),
                GmvPoint("今天", 28640.0)
            )
        }
        val gmv = trend.sumOf { it.amount }
        val orderCount = when (selectedRange) {
            AnalyticsRange.LAST_7_DAYS -> 4862
            AnalyticsRange.LAST_30_DAYS -> 19384
        }
        return AdminAnalyticsUiState(
            range = selectedRange,
            gmv = gmv,
            orderCount = orderCount,
            averageOrderValue = gmv / orderCount,
            newUsers = if (selectedRange == AnalyticsRange.LAST_7_DAYS) 126 else 518,
            trend = trend,
            categories = listOf(
                CategoryRevenue("主食套餐", 13640.0, 0.42f),
                CategoryRevenue("热菜", 9240.0, 0.28f),
                CategoryRevenue("饮品", 6260.0, 0.19f),
                CategoryRevenue("小食", 3600.0, 0.11f)
            ),
            payments = listOf(
                PaymentShare("校园钱包", 0.56f),
                PaymentShare("支付宝", 0.27f),
                PaymentShare("微信支付", 0.17f)
            ),
            stalls = listOf(
                StallRevenue("一食堂 · 风味小吃", 8920.0, 468),
                StallRevenue("二食堂 · 轻食窗口", 7460.0, 402),
                StallRevenue("一食堂 · 早餐铺", 6310.0, 356),
                StallRevenue("三食堂 · 川味档口", 5320.0, 291)
            ),
            risks = listOf(
                RiskMetric("订单取消率", "2.4%", true),
                RiskMetric("投诉率", "0.6%", true),
                RiskMetric("准时出餐率", "93.1%", true),
                RiskMetric("退款处理时长", "18 分钟", false)
            )
        )
    }
}
