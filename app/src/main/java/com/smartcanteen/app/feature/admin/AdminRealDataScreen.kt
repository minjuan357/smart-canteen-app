package com.smartcanteen.app.feature.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.smartcanteen.app.core.model.RiderVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.core.network.UiResult
import com.smartcanteen.app.core.network.safeApiCall
import com.smartcanteen.app.feature.common.EmptyStateCard
import com.smartcanteen.app.feature.common.RealDataAnchorViewModel
import com.smartcanteen.app.feature.common.SectionHeader

/** 管理端真实接口锚点：读取后端 /api/admin/rider/list 的配送员档案。 */
@Composable
fun AdminRealDataScreen(container: AppContainer, modifier: Modifier = Modifier) {
    val vm: RealDataAnchorViewModel<RiderVO> = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                RealDataAnchorViewModel<RiderVO> {
                    when (val result = safeApiCall {
                        container.api.adminRiderList(null, 1, 20)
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
            subtitle = "数据来自 /api/admin/rider/list，用于演示管理端已接入真实后端"
        )

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            Text(
                text = "真实接口 · GET /api/admin/rider/list",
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
                Text("正在读取真实配送员档案...")
            }

            state.error != null -> EmptyStateCard(
                title = "真实接口读取失败",
                description = state.error ?: "请检查网络或后端服务",
                action = { Button(onClick = { vm.load() }) { Text("重试") } }
            )

            state.items.isEmpty() -> EmptyStateCard(
                title = "后端暂无配送员档案",
                description = "请先在管理端创建配送员"
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.items) { rider -> RealRiderCard(rider) }
            }
        }
    }
}

@Composable
private fun RealRiderCard(rider: RiderVO) {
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
                text = rider.name ?: rider.username ?: "未命名配送员",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "账号 ${rider.username ?: "—"} · 手机 ${rider.phone ?: "—"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (rider.status == 1) "在岗" else "已停用",
                style = MaterialTheme.typography.bodyMedium,
                color = if (rider.status == 1) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}
