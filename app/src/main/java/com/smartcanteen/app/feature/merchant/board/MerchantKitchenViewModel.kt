package com.smartcanteen.app.feature.merchant.board

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class KitchenOrderStage(val label: String) {
    PREPARING("待出餐"),
    READY("待取餐"),
    COMPLETED("已完成")
}

data class KitchenOrder(
    val id: Long,
    val orderNo: String,
    val customerName: String,
    val itemSummary: String,
    val pickupCode: String,
    val amount: Double,
    val createdAt: String,
    val stage: KitchenOrderStage
)

enum class KitchenOrderFilter(val label: String) {
    ACTIVE("进行中"),
    PREPARING("待出餐"),
    READY("待取餐"),
    COMPLETED("已完成")
}

data class KitchenBoardUiState(
    val orders: List<KitchenOrder> = emptyList(),
    val filter: KitchenOrderFilter = KitchenOrderFilter.ACTIVE,
    val preparingCount: Int = 0,
    val readyCount: Int = 0,
    val completedCount: Int = 0
)

interface KitchenOrderRepository {
    val orders: StateFlow<List<KitchenOrder>>
    fun markReady(id: Long)
    fun verifyPickup(id: Long)
}

class InMemoryKitchenOrderRepository : KitchenOrderRepository {
    private val source = MutableStateFlow(
        listOf(
            KitchenOrder(
                id = 101,
                orderNo = "SC202611240101",
                customerName = "李同学",
                itemSummary = "宫保鸡丁盖饭 ×1、酸梅汤 ×1",
                pickupCode = "A-1048",
                amount = 19.0,
                createdAt = "12:18",
                stage = KitchenOrderStage.PREPARING
            ),
            KitchenOrder(
                id = 102,
                orderNo = "SC202611240102",
                customerName = "王同学",
                itemSummary = "番茄牛腩饭 ×2",
                pickupCode = "A-1049",
                amount = 36.0,
                createdAt = "12:22",
                stage = KitchenOrderStage.PREPARING
            ),
            KitchenOrder(
                id = 103,
                orderNo = "SC202611240103",
                customerName = "陈同学",
                itemSummary = "香辣鸡腿 ×1、黄金鸡块 ×1",
                pickupCode = "A-1050",
                amount = 15.0,
                createdAt = "12:06",
                stage = KitchenOrderStage.READY
            ),
            KitchenOrder(
                id = 104,
                orderNo = "SC202611240104",
                customerName = "赵同学",
                itemSummary = "时令蔬菜 ×1、番茄牛腩饭 ×1",
                pickupCode = "A-1051",
                amount = 23.0,
                createdAt = "11:58",
                stage = KitchenOrderStage.READY
            ),
            KitchenOrder(
                id = 105,
                orderNo = "SC202611240105",
                customerName = "周同学",
                itemSummary = "宫保鸡丁盖饭 ×1",
                pickupCode = "A-1042",
                amount = 15.0,
                createdAt = "11:42",
                stage = KitchenOrderStage.COMPLETED
            )
        )
    )

    override val orders: StateFlow<List<KitchenOrder>> = source

    override fun markReady(id: Long) {
        source.update { orders ->
            orders.map { order ->
                if (order.id == id && order.stage == KitchenOrderStage.PREPARING) {
                    order.copy(stage = KitchenOrderStage.READY)
                } else {
                    order
                }
            }
        }
    }

    override fun verifyPickup(id: Long) {
        source.update { orders ->
            orders.map { order ->
                if (order.id == id && order.stage == KitchenOrderStage.READY) {
                    order.copy(stage = KitchenOrderStage.COMPLETED)
                } else {
                    order
                }
            }
        }
    }
}

class MerchantKitchenViewModel(
    private val repository: KitchenOrderRepository = InMemoryKitchenOrderRepository()
) : ViewModel() {

    private val filter = MutableStateFlow(KitchenOrderFilter.ACTIVE)

    val uiState: StateFlow<KitchenBoardUiState> = combine(
        repository.orders,
        filter
    ) { orders, selectedFilter ->
        val visibleOrders = when (selectedFilter) {
            KitchenOrderFilter.ACTIVE -> orders.filter {
                it.stage != KitchenOrderStage.COMPLETED
            }
            KitchenOrderFilter.PREPARING -> orders.filter {
                it.stage == KitchenOrderStage.PREPARING
            }
            KitchenOrderFilter.READY -> orders.filter {
                it.stage == KitchenOrderStage.READY
            }
            KitchenOrderFilter.COMPLETED -> orders.filter {
                it.stage == KitchenOrderStage.COMPLETED
            }
        }

        KitchenBoardUiState(
            orders = visibleOrders,
            filter = selectedFilter,
            preparingCount = orders.count { it.stage == KitchenOrderStage.PREPARING },
            readyCount = orders.count { it.stage == KitchenOrderStage.READY },
            completedCount = orders.count { it.stage == KitchenOrderStage.COMPLETED }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KitchenBoardUiState()
    )

    fun onFilterChange(value: KitchenOrderFilter) {
        filter.value = value
    }

    fun markReady(id: Long) {
        repository.markReady(id)
    }

    fun verifyPickup(id: Long) {
        repository.verifyPickup(id)
    }
}
