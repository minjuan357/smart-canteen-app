package com.smartcanteen.app.feature.student.menu

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed as columnItemsIndexed
import androidx.compose.foundation.lazy.items as rowItems
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.core.model.DishVO
import com.smartcanteen.app.core.model.SaleRankVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.student.common.CapsuleChip
import com.smartcanteen.app.feature.student.common.DishImage
import com.smartcanteen.app.feature.student.common.SectionTitle
import com.smartcanteen.app.feature.student.common.StudentCard
import com.smartcanteen.app.feature.student.common.StudentEmptyState
import com.smartcanteen.app.feature.student.common.StudentError
import com.smartcanteen.app.feature.student.common.StudentLoading
import com.smartcanteen.app.feature.student.common.formatMoney
import com.smartcanteen.app.theme.CanteenDisabled
import com.smartcanteen.app.theme.CanteenDivider
import com.smartcanteen.app.theme.CanteenLightOrange
import com.smartcanteen.app.theme.CanteenTextSecondary
import com.smartcanteen.app.theme.StudentPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    container: AppContainer,
    onOpenCart: () -> Unit = {}
) {
    val vm: MenuViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = MenuViewModel(container) as T
        }
    )
    val state by vm.uiState.collectAsState()
    var showHot by remember { mutableStateOf(false) }
    var keywordInput by remember { mutableStateOf("") }
    var selectedDish by remember { mutableStateOf<DishVO?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val addResult by vm.addResult.collectAsState()

    LaunchedEffect(Unit) { vm.load() }
    LaunchedEffect(addResult) {
        addResult?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearAddResult()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .imePadding()
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionTitle(title = "菜品菜单", subtitle = "按分类挑选，或直接搜索想吃的菜")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = keywordInput,
                        onValueChange = { keywordInput = it },
                        placeholder = { Text("搜索菜品名称") },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Search,
                                contentDescription = null,
                                tint = CanteenTextSecondary
                            )
                        },
                        trailingIcon = {
                            if (keywordInput.isNotBlank()) {
                                IconButton(onClick = {
                                    keywordInput = ""
                                    vm.search("")
                                }) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = "清空搜索",
                                        tint = CanteenTextSecondary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { vm.search(keywordInput) }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StudentPrimary,
                            unfocusedBorderColor = CanteenDivider,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { vm.search(keywordInput) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(56.dp)
                    ) { Text("搜索") }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { showHot = !showHot },
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (showHot) CanteenLightOrange else Color.White,
                            contentColor = if (showHot) StudentPrimary else CanteenTextSecondary
                        )
                    ) {
                        Icon(Icons.Filled.LocalFireDepartment, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (showHot) "全部菜品" else "热销榜")
                    }
                    OutlinedButton(
                        onClick = onOpenCart,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = StudentPrimary
                        )
                    ) {
                        Icon(Icons.Filled.ShoppingCart, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("购物车")
                    }
                }
            }

            when (val s = state) {
                MenuUiState.Loading -> StudentLoading(Modifier.fillMaxSize())

                is MenuUiState.Error -> StudentError(
                    message = s.message,
                    onRetry = { vm.load() },
                    modifier = Modifier.fillMaxSize()
                )

                is MenuUiState.Success -> {
                    if (showHot) {
                        HotList(
                            hotDishes = s.hotDishes,
                            dishes = s.allDishes,
                            onDishClick = { dish ->
                                if (dish != null) {
                                    selectedDish = dish
                                } else {
                                    showHot = false
                                }
                            }
                        )
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems(s.categories) { tab ->
                                val id = tab.id
                                val selected = if (id == null) {
                                    s.selectedCategoryIds.isEmpty()
                                } else {
                                    id in s.selectedCategoryIds
                                }
                                CapsuleChip(
                                    text = tab.name,
                                    selected = selected,
                                    onClick = { vm.toggleCategory(id) }
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        if (s.dishes.isEmpty()) {
                            StudentEmptyState(
                                icon = Icons.Filled.Search,
                                title = "没有找到相关菜品",
                                description = "换个关键词或分类再试试",
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    bottom = 24.dp
                                ),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                gridItems(s.dishes) { dish ->
                                    DishCard(
                                        dish = dish,
                                        onClick = { selectedDish = dish },
                                        onAdd = { dish.id?.let { vm.addToCart(it, 1) } }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedDish?.let { dish ->
        val soldOut = dish.isLimited == 1 && (dish.dailyStock ?: 0) <= 0
        ModalBottomSheet(onDismissRequest = { selectedDish = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DishImage(
                    imageUrl = dish.image,
                    dishId = dish.id,
                    contentDescription = dish.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Text(
                    text = dish.name ?: "未命名菜品",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = dish.description ?: "暂无描述",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CanteenTextSecondary
                )
                Text(
                    text = "所属档口：${dish.stallName ?: "—"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CanteenTextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "¥${formatMoney(dish.price)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = StudentPrimary
                    )
                    Text(
                        text = "销量 ${dish.saleCount ?: 0} · 评分 ${formatScore(dish.avgScore)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CanteenTextSecondary
                    )
                }
                if (dish.isLimited == 1) {
                    Text(
                        text = if (soldOut) "今日已售罄" else "今日余量 ${dish.dailyStock ?: 0}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (soldOut) CanteenDisabled else MaterialTheme.colorScheme.error
                    )
                }
                Button(
                    onClick = {
                        dish.id?.let { vm.addToCart(it, 1) }
                        selectedDish = null
                    },
                    enabled = !soldOut && dish.id != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (soldOut) "已售罄" else "加入购物车")
                }
            }
        }
    }
}

@Composable
private fun DishCard(
    dish: DishVO,
    onClick: () -> Unit,
    onAdd: () -> Unit
) {
    val soldOut = dish.isLimited == 1 && (dish.dailyStock ?: 0) <= 0
    StudentCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        DishImage(
            imageUrl = dish.image,
            dishId = dish.id,
            contentDescription = dish.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
        )
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = dish.name ?: "未命名菜品",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "¥${formatMoney(dish.price)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = StudentPrimary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = formatScore(dish.avgScore),
                        style = MaterialTheme.typography.labelSmall,
                        color = CanteenTextSecondary
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "销量 ${dish.saleCount ?: 0}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CanteenTextSecondary
                )
                if (dish.isLimited == 1) {
                    Text(
                        text = if (soldOut) "已售罄" else "余量 ${dish.dailyStock ?: 0}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (soldOut) CanteenDisabled else MaterialTheme.colorScheme.error
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (soldOut) "已售罄" else "加入购物车",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (soldOut) CanteenDisabled else CanteenTextSecondary
                )
                Spacer(Modifier.width(6.dp))
                Surface(
                    onClick = onAdd,
                    enabled = !soldOut,
                    shape = CircleShape,
                    color = if (soldOut) CanteenDisabled else StudentPrimary,
                    contentColor = Color.White,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = if (soldOut) "已售罄" else "加入购物车",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HotList(
    hotDishes: List<SaleRankVO>,
    dishes: List<DishVO>,
    onDishClick: (DishVO?) -> Unit
) {
    if (hotDishes.isEmpty()) {
        StudentEmptyState(
            icon = Icons.Filled.LocalFireDepartment,
            title = "暂无热销数据",
            description = "有订单后这里会显示真实销量排行",
            modifier = Modifier.fillMaxSize()
        )
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle(title = "热销榜", subtitle = "来自真实订单销量")
        }
        columnItemsIndexed(hotDishes) { index, hot ->
            val rank = index + 1
            val dish = dishes.firstOrNull { it.id == hot.dishId }
            StudentCard(
                onClick = { onDishClick(dish) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (rank <= 3) StudentPrimary else CanteenLightOrange,
                        contentColor = if (rank <= 3) Color.White else StudentPrimary
                    ) {
                        Text(
                            text = if (rank <= 3) "$rank" else "#$rank",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    DishImage(
                        imageUrl = dish?.image,
                        dishId = hot.dishId,
                        contentDescription = hot.name,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = hot.name ?: "未命名",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "销量 ${hot.saleCount ?: 0} · 评分 ${formatScore(hot.score)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CanteenTextSecondary
                        )
                    }
                    if (dish != null) {
                        Text(
                            text = "¥${formatMoney(dish.price)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = StudentPrimary
                        )
                    }
                }
            }
        }
    }
}

private fun formatScore(score: Double?): String =
    if (score == null) "暂无" else String.format(java.util.Locale.US, "%.1f", score)
