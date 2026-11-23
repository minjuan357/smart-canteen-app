package com.smartcanteen.app.feature.merchant.dish

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class MerchantDish(
    val id: Long,
    val name: String,
    val category: String,
    val price: Double,
    val dailyStock: Int,
    val soldCount: Int,
    val isOnShelf: Boolean
)

enum class MerchantDishFilter(val label: String) {
    ALL("全部"),
    ON_SHELF("出售中"),
    OFF_SHELF("已下架")
}

data class MerchantDishUiState(
    val dishes: List<MerchantDish> = emptyList(),
    val query: String = "",
    val filter: MerchantDishFilter = MerchantDishFilter.ALL,
    val totalCount: Int = 0,
    val onShelfCount: Int = 0,
    val lowStockCount: Int = 0
)

interface MerchantDishRepository {
    val dishes: StateFlow<List<MerchantDish>>
    fun setOnShelf(id: Long, onShelf: Boolean)
    fun updateStock(id: Long, stock: Int)
}

/**
 * 后端未就绪时的演示数据源。后续接入商家菜品接口时只需替换该 Repository。
 */
class InMemoryMerchantDishRepository : MerchantDishRepository {
    private val source = MutableStateFlow(
        listOf(
            MerchantDish(1, "宫保鸡丁盖饭", "主食", 15.0, 42, 126, true),
            MerchantDish(2, "番茄牛腩饭", "主食", 18.0, 26, 98, true),
            MerchantDish(3, "香辣鸡腿", "热菜", 8.0, 8, 187, true),
            MerchantDish(4, "冰镇酸梅汤", "饮品", 4.0, 65, 214, true),
            MerchantDish(5, "黄金鸡块", "小食", 7.0, 5, 163, false),
            MerchantDish(6, "时令蔬菜", "热菜", 5.0, 30, 76, true)
        )
    )

    override val dishes: StateFlow<List<MerchantDish>> = source

    override fun setOnShelf(id: Long, onShelf: Boolean) {
        source.update { dishes ->
            dishes.map { dish -> if (dish.id == id) dish.copy(isOnShelf = onShelf) else dish }
        }
    }

    override fun updateStock(id: Long, stock: Int) {
        source.update { dishes ->
            dishes.map { dish ->
                if (dish.id == id) dish.copy(dailyStock = stock.coerceAtLeast(0)) else dish
            }
        }
    }
}

class MerchantDishViewModel(
    private val repository: MerchantDishRepository = InMemoryMerchantDishRepository()
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(MerchantDishFilter.ALL)

    val uiState: StateFlow<MerchantDishUiState> = combine(
        repository.dishes,
        query,
        filter
    ) { dishes, keyword, selectedFilter ->
        val normalizedQuery = keyword.trim()
        val visibleDishes = dishes.filter { dish ->
            val matchesQuery = normalizedQuery.isBlank() ||
                dish.name.contains(normalizedQuery, ignoreCase = true) ||
                dish.category.contains(normalizedQuery, ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                MerchantDishFilter.ALL -> true
                MerchantDishFilter.ON_SHELF -> dish.isOnShelf
                MerchantDishFilter.OFF_SHELF -> !dish.isOnShelf
            }
            matchesQuery && matchesFilter
        }

        MerchantDishUiState(
            dishes = visibleDishes,
            query = keyword,
            filter = selectedFilter,
            totalCount = dishes.size,
            onShelfCount = dishes.count { it.isOnShelf },
            lowStockCount = dishes.count { it.dailyStock in 1..10 }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MerchantDishUiState()
    )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onFilterChange(value: MerchantDishFilter) {
        filter.value = value
    }

    fun setOnShelf(id: Long, onShelf: Boolean) {
        repository.setOnShelf(id, onShelf)
    }

    fun changeStock(id: Long, currentStock: Int, delta: Int) {
        repository.updateStock(id, currentStock + delta)
    }
}
