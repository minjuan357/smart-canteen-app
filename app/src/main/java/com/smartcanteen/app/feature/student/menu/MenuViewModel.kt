package com.smartcanteen.app.feature.student.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcanteen.app.core.model.CartAddDTO
import com.smartcanteen.app.core.model.DishVO
import com.smartcanteen.app.core.model.SaleRankVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.core.network.UiResult
import com.smartcanteen.app.core.network.safeApiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 分类导航项，id = null 表示「全部」 */
data class CategoryTab(val id: Long?, val name: String)

sealed interface MenuUiState {
    object Loading : MenuUiState
    data class Success(
        val dishes: List<DishVO>,
        val categories: List<CategoryTab>,
        val hotDishes: List<SaleRankVO>,
        val selectedCategoryId: Long? = null
    ) : MenuUiState
    data class Error(val message: String) : MenuUiState
}

class MenuViewModel(private val container: AppContainer) : ViewModel() {

    private val _uiState = MutableStateFlow<MenuUiState>(MenuUiState.Loading)
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    private val _addResult = MutableStateFlow<String?>(null)
    val addResult: StateFlow<String?> = _addResult.asStateFlow()

    private var keyword: String = ""
    private var categoryId: Long? = null

    fun load() {
        viewModelScope.launch {
            _uiState.value = MenuUiState.Loading
            // 菜品列表与热销榜并行加载（热销榜失败不影响主列表）
            val dishesResult = safeApiCall {
                container.api.dishPage(
                    keyword = keyword.ifBlank { null },
                    categoryId = categoryId,
                    pageSize = 50
                )
            }
            val hotResult = safeApiCall { container.api.dishHot(limit = 10) }

            if (dishesResult is UiResult.Success) {
                val dishes = dishesResult.data.list.orEmpty()
                // 分类 tab 从当前结果中去重生成（后端暂无独立分类接口）
                val categories = buildList {
                    add(CategoryTab(null, "全部"))
                    dishes.mapNotNull { dish ->
                        dish.categoryId?.let { CategoryTab(it, dish.categoryName ?: "未分类") }
                    }.distinctBy { it.id }.let { addAll(it) }
                }
                _uiState.value = MenuUiState.Success(
                    dishes = dishes,
                    categories = categories,
                    hotDishes = if (hotResult is UiResult.Success) hotResult.data else emptyList(),
                    selectedCategoryId = categoryId
                )
            } else {
                val msg = (dishesResult as? UiResult.Error)?.message ?: "未知错误"
                _uiState.value = MenuUiState.Error("加载菜品失败：$msg")
            }
        }
    }

    fun search(newKeyword: String) {
        keyword = newKeyword
        load()
    }

    fun selectCategory(id: Long?) {
        categoryId = id
        load()
    }

    /** 真正写入购物车（B2 的加购改为调后端，串起 B3 下单流程） */
    fun addToCart(dishId: Long, quantity: Int = 1) {
        viewModelScope.launch {
            when (val result = safeApiCall {
                container.api.cartAdd(CartAddDTO(dishId, quantity))
            }) {
                is UiResult.Success -> _addResult.value = "已加入购物车"
                is UiResult.Error -> _addResult.value = "加入失败：${result.message}"
                UiResult.Loading -> Unit
            }
        }
    }

    fun clearAddResult() {
        _addResult.value = null
    }
}
