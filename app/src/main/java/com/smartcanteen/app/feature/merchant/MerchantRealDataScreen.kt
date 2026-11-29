package com.smartcanteen.app.feature.merchant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.core.model.DishVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.core.network.UiResult
import com.smartcanteen.app.core.network.safeApiCall
import com.smartcanteen.app.feature.common.EmptyStateCard
import com.smartcanteen.app.feature.common.RealDataAnchorViewModel
import com.smartcanteen.app.feature.common.SectionHeader

/** 商家端真实接口锚点：读取后端 /api/dish/page 的菜品基础信息。 */
@Composable
fun MerchantRealDataScreen(container: AppContainer, modifier: Modifier = Modifier) {
    val vm: RealDataAnchorViewModel<DishVO> = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                RealDataAnchorViewModel<DishVO> {
                    when (val result = safeApiCall {
                        container.api.dishPage(null, null, null, null, 1, 20)
                    }) {
                        is UiResult.Success -> UiResult.Success(result.data.list.orEmpty())
                        is UiResult.Error -> UiResult.Error(result.message, result.code)
                        UiResult.Loading -> UiResult.Loading
                    }
                } as T
        }
    )
    val state by vm.uiState.collectAsState()

    LaunchedEffect(Unit) { vm.load() }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = "真实接口演示",
            subtitle = "数据来自 /api/dish/page，用于演示商家端已接入真实后端"
        )

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            Text(
                text = "真实接口 · GET /api/dish/page",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }

        when {
            state.loading -> Row(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator()
                Spacer(Modifier.padding(horizontal = 8.dp))
                Text("正在读取真实菜品数据...")
            }

            state.error != null -> EmptyStateCard(
                title = "真实接口读取失败",
                description = state.error ?: "请检查网络或后端服务",
                action = {
                    Button(onClick = { vm.load() }) { Text("重试") }
                }
            )

            state.items.isEmpty() -> EmptyStateCard(
                title = "后端暂无菜品数据",
                description = "请先在数据库或管理端录入菜品"
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.items) { dish ->
                    RealDishCard(dish)
                }
            }
        }
    }
}

@Composable
private fun RealDishCard(dish: DishVO) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = dish.name ?: "未命名菜品",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${dish.stallName ?: "档口未知"} · ${dish.categoryName ?: "未分类"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "¥${String.format(java.util.Locale.US, "%.2f", dish.price ?: 0.0)} · 今日余量 ${dish.dailyStock ?: 0}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(2.dp))
        }
    }
}
