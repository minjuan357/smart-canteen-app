package com.smartcanteen.app.feature.admin.riders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class DeliveryOrderStage(val label: String) {
    PENDING("待分配"),
    ASSIGNED("配送中"),
    DELIVERED("已送达")
}

enum class DeliveryOrderFilter(val label: String) {
    ALL("全部"),
    PENDING("待分配"),
    ASSIGNED("配送中"),
    DELIVERED("已送达")
}

data class DeliveryRiderOption(
    val id: Long,
    val name: String
)

data class AdminDeliveryOrder(
    val id: Long,
    val orderNo: String,
    val customerName: String,
    val deliveryLocation: String,
    val itemSummary: String,
    val deliveryFee: Double,
    val riderId: Long? = null,
    val riderName: String? = null,
    val stage: DeliveryOrderStage,
    val feeSettled: Boolean = false
)

data class DeliveryDispatchUiState(
    val orders: List<AdminDeliveryOrder> = emptyList(),
    val filter: DeliveryOrderFilter = DeliveryOrderFilter.PENDING,
    val riders: List<DeliveryRiderOption> = emptyList(),
    val pendingCount: Int = 0,
    val assignedCount: Int = 0,
    val deliveredCount: Int = 0,
    val settledAmount: Double = 0.0
)

class AdminDeliveryViewModel : ViewModel() {
    private val riders = listOf(
        DeliveryRiderOption(1, "配送员甲"),
        DeliveryRiderOption(2, "配送员乙"),
        DeliveryRiderOption(3, "配送员丙"),
        DeliveryRiderOption(5, "配送员戊")
    )
    private val source = MutableStateFlow(
        listOf(
            AdminDeliveryOrder(
                id = 201,
                orderNo = "DL202611240201",
                customerName = "李同学",
                deliveryLocation = "桃李苑 3 栋 502",
                itemSummary = "番茄牛腩饭 ×1",
                deliveryFee = 2.0,
                stage = DeliveryOrderStage.PENDING
            ),
            AdminDeliveryOrder(
                id = 202,
                orderNo = "DL202611240202",
                customerName = "王同学",
                deliveryLocation = "图书馆东门",
                itemSummary = "宫保鸡丁盖饭 ×2",
                deliveryFee = 2.0,
                stage = DeliveryOrderStage.PENDING
            ),
            AdminDeliveryOrder(
                id = 203,
                orderNo = "DL202611240203",
                customerName = "陈同学",
                deliveryLocation = "教学楼 A 区 203",
                itemSummary = "冰镇酸梅汤 ×2",
                deliveryFee = 2.0,
                stage = DeliveryOrderStage.PENDING
            ),
            AdminDeliveryOrder(
                id = 204,
                orderNo = "DL202611240204",
                customerName = "赵同学",
                deliveryLocation = "梅园 2 栋 318",
                itemSummary = "香辣鸡腿 ×1",
                deliveryFee = 2.0,
                riderId = 1,
                riderName = "配送员甲",
                stage = DeliveryOrderStage.ASSIGNED
            ),
            AdminDeliveryOrder(
                id = 205,
                orderNo = "DL202611240205",
                customerName = "周同学",
                deliveryLocation = "体育馆南门",
                itemSummary = "时令蔬菜 ×1",
                deliveryFee = 2.0,
                riderId = 2,
                riderName = "配送员乙",
                stage = DeliveryOrderStage.ASSIGNED
            ),
            AdminDeliveryOrder(
                id = 206,
                orderNo = "DL202611240206",
                customerName = "郑同学",
                deliveryLocation = "竹园 1 栋 101",
                itemSummary = "黄金鸡块 ×1",
                deliveryFee = 2.0,
                riderId = 5,
                riderName = "配送员戊",
                stage = DeliveryOrderStage.DELIVERED,
                feeSettled = true
            )
        )
    )
    private val filter = MutableStateFlow(DeliveryOrderFilter.PENDING)

    val uiState: StateFlow<DeliveryDispatchUiState> = combine(
        source,
        filter
    ) { orders, selectedFilter ->
        val visibleOrders = when (selectedFilter) {
            DeliveryOrderFilter.ALL -> orders
            DeliveryOrderFilter.PENDING -> orders.filter {
                it.stage == DeliveryOrderStage.PENDING
            }
            DeliveryOrderFilter.ASSIGNED -> orders.filter {
                it.stage == DeliveryOrderStage.ASSIGNED
            }
            DeliveryOrderFilter.DELIVERED -> orders.filter {
                it.stage == DeliveryOrderStage.DELIVERED
            }
        }
        DeliveryDispatchUiState(
            orders = visibleOrders,
            filter = selectedFilter,
            riders = riders,
            pendingCount = orders.count { it.stage == DeliveryOrderStage.PENDING },
            assignedCount = orders.count { it.stage == DeliveryOrderStage.ASSIGNED },
            deliveredCount = orders.count { it.stage == DeliveryOrderStage.DELIVERED },
            settledAmount = orders
                .filter { it.feeSettled }
                .sumOf { it.deliveryFee }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DeliveryDispatchUiState()
    )

    fun onFilterChange(value: DeliveryOrderFilter) {
        filter.value = value
    }

    fun assign(orderId: Long, riderId: Long) {
        val rider = riders.firstOrNull { it.id == riderId } ?: return
        source.update { orders ->
            orders.map { order ->
                if (order.id == orderId && order.stage == DeliveryOrderStage.PENDING) {
                    order.copy(
                        riderId = rider.id,
                        riderName = rider.name,
                        stage = DeliveryOrderStage.ASSIGNED
                    )
                } else {
                    order
                }
            }
        }
    }

    fun markDelivered(orderId: Long) {
        source.update { orders ->
            orders.map { order ->
                if (order.id == orderId && order.stage == DeliveryOrderStage.ASSIGNED) {
                    order.copy(
                        stage = DeliveryOrderStage.DELIVERED,
                        feeSettled = true
                    )
                } else {
                    order
                }
            }
        }
    }
}
