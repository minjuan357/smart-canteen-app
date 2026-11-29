package com.smartcanteen.app.feature.student

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.core.model.DishVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.student.common.DishImage
import com.smartcanteen.app.feature.student.common.SectionTitle
import com.smartcanteen.app.feature.student.common.StudentCard
import com.smartcanteen.app.feature.student.common.StudentEmptyState
import com.smartcanteen.app.feature.student.common.StudentError
import com.smartcanteen.app.feature.student.common.StudentLoading
import com.smartcanteen.app.feature.student.common.formatMoney
import com.smartcanteen.app.feature.student.menu.MenuUiState
import com.smartcanteen.app.feature.student.menu.MenuViewModel
import com.smartcanteen.app.theme.CanteenLightOrange
import com.smartcanteen.app.theme.CanteenTextSecondary
import com.smartcanteen.app.theme.StudentPrimary

/** 学生端首页：欢迎区 + 搜索/快捷入口 + 真实热销菜品推荐（复用菜单 VM 的现有接口数据）。 */
@Composable
fun HomeScreen(
    container: AppContainer,
    onGoOrder: () -> Unit,
    onGoOrders: () -> Unit,
    onGoWallet: () -> Unit,
    onGoProfile: () -> Unit
) {
    val vm: MenuViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = MenuViewModel(container) as T
        }
    )
    val state by vm.uiState.collectAsState()

    LaunchedEffect(Unit) { vm.load() }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            StudentCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CanteenLightOrange,
                        contentColor = StudentPrimary
                    ) {
                        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Restaurant,
                                contentDescription = null,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "智慧校园食堂",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "在线点餐 · 自取堂食配送 · 校园配送员送达",
                            style = MaterialTheme.typography.bodySmall,
                            color = CanteenTextSecondary
                        )
                    }
                }
            }

            Surface(
                onClick = onGoOrder,
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = null,
                        tint = CanteenTextSecondary
                    )
                    Text(
                        text = "搜索菜品，浏览今日菜单",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CanteenTextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        Icons.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = StudentPrimary
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(title = "快捷入口")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickEntry("开始点餐", Icons.Filled.Restaurant, onGoOrder)
                    QuickEntry("我的订单", Icons.Filled.ReceiptLong, onGoOrders)
                    QuickEntry("我的钱包", Icons.Filled.AccountBalanceWallet, onGoWallet)
                    QuickEntry("我的服务", Icons.Filled.Person, onGoProfile)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(
                    title = "热销推荐",
                    subtitle = "来自真实订单销量",
                    action = {
                        TextButton(onClick = onGoOrder) { Text("去点餐") }
                    }
                )
                when (val s = state) {
                    MenuUiState.Loading -> StudentLoading(
                        Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    )

                    is MenuUiState.Error -> StudentError(
                        message = s.message,
                        onRetry = { vm.load() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )

                    is MenuUiState.Success -> {
                        if (s.hotDishes.isEmpty()) {
                            StudentEmptyState(
                                icon = Icons.Filled.LocalFireDepartment,
                                title = "暂无热销数据",
                                description = "有订单后这里会显示真实销量排行",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                            )
                        } else {
                            s.hotDishes.take(4).forEachIndexed { index, hot ->
                                val dish = s.allDishes.firstOrNull { it.id == hot.dishId }
                                HotDishRow(
                                    name = hot.name,
                                    saleCount = hot.saleCount,
                                    score = hot.score,
                                    dish = dish,
                                    rank = index + 1,
                                    onClick = onGoOrder
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.QuickEntry(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    StudentCard(onClick = onClick, modifier = Modifier.weight(1f)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = CanteenLightOrange,
                contentColor = StudentPrimary
            ) {
                Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HotDishRow(
    name: String?,
    saleCount: Int?,
    score: Double?,
    dish: DishVO?,
    rank: Int,
    onClick: () -> Unit
) {
    StudentCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DishImage(
                imageUrl = dish?.image,
                dishId = dish?.id,
                contentDescription = name,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = name ?: "未命名菜品",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "销量 ${saleCount ?: 0} · 评分 ${
                        if (score == null) "暂无" else String.format(
                            java.util.Locale.US,
                            "%.1f",
                            score
                        )
                    }",
                    style = MaterialTheme.typography.bodySmall,
                    color = CanteenTextSecondary
                )
                if (dish != null) {
                    Text(
                        text = "¥${formatMoney(dish.price)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = StudentPrimary
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (rank <= 3) StudentPrimary else CanteenLightOrange,
                contentColor = if (rank <= 3) Color.White else StudentPrimary
            ) {
                Text(
                    text = if (rank <= 3) "TOP $rank" else "#$rank",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}
