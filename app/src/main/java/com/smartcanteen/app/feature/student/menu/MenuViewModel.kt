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
        /** 未筛选的全量菜品，供热销榜复用同一份图片数据，不改变筛选结果。 */
        val allDishes: List<DishVO> = emptyList(),
        val categories: List<CategoryTab>,
        val hotDishes: List<SaleRankVO>,
        val selectedCategoryIds: Set<Long> = emptySet()
    ) : MenuUiState
    data class Error(val message: String) : MenuUiState
}

class MenuViewModel(private val container: AppContainer) : ViewModel() {

    private val _uiState = MutableStateFlow<MenuUiState>(MenuUiState.Loading)
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    private val _addResult = MutableStateFlow<String?>(null)
    val addResult: StateFlow<String?> = _addResult.asStateFlow()

    private var keyword: String = ""
    /** 后端只支持单分类筛选，所以这里拉全量后在本地按多个分类过滤 */
    private var allDishes: List<DishVO> = emptyList()
    private var categories: List<CategoryTab> = emptyList()
    private var hotDishes: List<SaleRankVO> = emptyList()
    private val selectedCategoryIds = mutableSetOf<Long>()

    fun load() {
        viewModelScope.launch {
            _uiState.value = MenuUiState.Loading
            // 不传 categoryId：服务端只支持单分类，分类筛选交给本地做
            val dishesResult = safeApiCall {
                container.api.dishPage(
                    keyword = keyword.ifBlank { null },
                    pageSize = 50
                )
            }
            val hotResult = safeApiCall { container.api.dishHot(limit = 10) }

            if (dishesResult is UiResult.Success) {
                allDishes = dishesResult.data.list.orEmpty()
                hotDishes = if (hotResult is UiResult.Success) hotResult.data else emptyList()
                // 分类列表只在首次加载时生成，之后筛选不再重建，避免按钮消失
                if (categories.isEmpty()) {
                    categories = buildList {
                        add(CategoryTab(null, "全部"))
                        allDishes.mapNotNull { dish ->
                            dish.categoryId?.let { CategoryTab(it, dish.categoryName ?: "未分类") }
                        }.distinctBy { it.id }.let { addAll(it) }
                    }
                }
                publishState()
            } else {
                val msg = (dishesResult as? UiResult.Error)?.message ?: "未知错误"
                _uiState.value = MenuUiState.Error("加载菜品失败：$msg")
            }
        }
    }

    /** 只重算列表，不重新请求网络，切换分类时不会闪加载态 */
    private fun publishState() {
        val visible = if (selectedCategoryIds.isEmpty()) {
            allDishes
        } else {
            allDishes.filter { dish ->
                dish.categoryId?.let { it in selectedCategoryIds } == true
            }
        }
        _uiState.value = MenuUiState.Success(
            dishes = visible,
            allDishes = allDishes,
            categories = categories,
            hotDishes = hotDishes,
            selectedCategoryIds = selectedCategoryIds.toSet()
        )
    }

    fun search(newKeyword: String) {
        keyword = newKeyword
        load()
    }

    /** 分类支持多选；null（全部）会清空选择 */
    fun toggleCategory(id: Long?) {
        if (id == null) {
            selectedCategoryIds.clear()
        } else {
            if (!selectedCategoryIds.add(id)) selectedCategoryIds.remove(id)
        }
        if (_uiState.value is MenuUiState.Success) {
            publishState()
        } else {
            load()
        }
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
