package com.smartcanteen.app.feature.student.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.smartcanteen.app.core.model.DishVO
import com.smartcanteen.app.core.network.AppContainer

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

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = keywordInput,
                    onValueChange = { keywordInput = it },
                    label = { Text("搜索菜品") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = { vm.search(keywordInput) }) { Text("搜索") }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = { showHot = !showHot }) {
                    Text(if (showHot) "全部菜品" else "热销榜")
                }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = onOpenCart) {
                    Text("🛒购物车")
                }
            }

            when (val s = state) {
                MenuUiState.Loading -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                is MenuUiState.Error -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(s.message, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { vm.load() }) { Text("重试") }
                    }
                }

                is MenuUiState.Success -> {
                    if (showHot) {
                        HotList(hotDishes = s.hotDishes)
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            lazyItems(s.categories) { tab ->
                                FilterChip(
                                    selected = tab.id == s.selectedCategoryId,
                                    onClick = { vm.selectCategory(tab.id) },
                                    label = { Text(tab.name) }
                                )
                            }
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            gridItems(s.dishes) { dish ->
                                DishCard(dish = dish, onClick = { selectedDish = dish })
                            }
                        }
                    }
                }
            }
        }
    }

    selectedDish?.let { dish ->
        ModalBottomSheet(onDismissRequest = { selectedDish = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(dish.name ?: "未命名", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                Text(dish.description ?: "暂无描述", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    "¥${dish.price ?: 0.0}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("销量 ${dish.saleCount ?: 0} · 评分 ${dish.avgScore ?: 0.0}")
                if (dish.isLimited == 1) {
                    Text("今日余量 ${dish.dailyStock ?: 0}")
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        dish.id?.let { vm.addToCart(it, 1) }
                        selectedDish = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("加入购物车") }
            }
        }
    }
}

@Composable
private fun DishCard(dish: DishVO, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column {
            // 后端 image 多为空，空值时用渐变占位图兜底，保证演示不开天窗
            if (dish.image.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFFB74D), Color(0xFFFF7043))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🍜", style = MaterialTheme.typography.displaySmall)
                }
            } else {
                AsyncImage(
                    model = dish.image,
                    contentDescription = dish.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                )
            }
            Column(Modifier.padding(8.dp)) {
                Text(
                    text = dish.name ?: "未命名",
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = "¥${dish.price ?: 0.0}",
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "销量 ${dish.saleCount ?: 0} · 评分 ${dish.avgScore ?: 0.0}",
                    style = MaterialTheme.typography.bodySmall
                )
                if (dish.isLimited == 1) {
                    Text(
                        text = "余量 ${dish.dailyStock ?: 0}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun HotList(hotDishes: List<com.smartcanteen.app.core.model.SaleRankVO>) {
    if (hotDishes.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("暂无热销数据")
        }
        return
    }
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text("🔥 热销榜", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        hotDishes.forEachIndexed { index, hot ->
            ListItem(
                headlineContent = { Text(hot.name ?: "未命名") },
                supportingContent = { Text("销量 ${hot.saleCount ?: 0} · 评分 ${hot.score ?: 0.0}") },
                trailingContent = { Text("#${index + 1}") }
            )
            HorizontalDivider()
        }
    }
}
