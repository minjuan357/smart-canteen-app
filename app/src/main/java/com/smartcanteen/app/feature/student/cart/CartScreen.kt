package com.smartcanteen.app.feature.student.cart

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.core.model.CartVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.student.common.DishImage
import com.smartcanteen.app.feature.student.common.StudentCard
import com.smartcanteen.app.feature.student.common.StudentConfirmDialog
import com.smartcanteen.app.feature.student.common.StudentEmptyState
import com.smartcanteen.app.feature.student.common.StudentError
import com.smartcanteen.app.feature.student.common.StudentLoading
import com.smartcanteen.app.feature.student.common.StudentTopBar
import com.smartcanteen.app.feature.student.common.formatMoney
import com.smartcanteen.app.theme.CanteenLightOrange
import com.smartcanteen.app.theme.CanteenTextSecondary
import com.smartcanteen.app.theme.StudentPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onCheckout: (List<CartVO>) -> Unit,
    onGoOrder: (() -> Unit)? = null
) {
    val goOrder = onGoOrder ?: onBack
    val vm: CartViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = CartViewModel(container) as T
        }
    )
    val state by vm.uiState.collectAsState()
    val message by vm.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingDeleteId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) { vm.load() }
    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { StudentTopBar(title = "购物车", onBack = onBack) },
        bottomBar = {
            val s = state as? CartUiState.Success
            if (s != null && s.items.isNotEmpty()) {
                Surface(
                    color = Color.White,
                    tonalElevation = 3.dp,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "已选 ${s.selectedIds.size} 项",
                                style = MaterialTheme.typography.bodySmall,
                                color = CanteenTextSecondary
                            )
                            Text(
                                text = "¥${formatMoney(s.selectedTotal)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = StudentPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = {
                                onCheckout(s.items.filter {
                                    it.id?.let { id -> id in s.selectedIds } == true
                                })
                            },
                            enabled = s.selectedIds.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("去结算") }
                    }
                }
            }
        }
    ) { padding ->
        when (val s = state) {
            CartUiState.Loading -> StudentLoading(Modifier.fillMaxSize().padding(padding))

            is CartUiState.Error -> StudentError(
                message = s.message,
                onRetry = { vm.load() },
                modifier = Modifier.fillMaxSize().padding(padding)
            )

            is CartUiState.Success -> {
                if (s.items.isEmpty()) {
                    StudentEmptyState(
                        icon = Icons.Filled.ShoppingCart,
                        title = "购物车还是空的",
                        description = "去点餐页面挑选喜欢的菜品吧",
                        action = { Button(onClick = goOrder) { Text("去点餐") } },
                        modifier = Modifier.fillMaxSize().padding(padding)
                    )
                } else {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = s.selectedIds.size == s.items.size,
                                onCheckedChange = { vm.selectAll(it) }
                            )
                            Text("全选")
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = "共 ${s.items.size} 件商品",
                                style = MaterialTheme.typography.bodySmall,
                                color = CanteenTextSecondary
                            )
                        }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                top = 0.dp,
                                end = 16.dp,
                                bottom = 12.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(s.items) { item ->
                                val id = item.id
                                CartItemRow(
                                    item = item,
                                    selected = id?.let { it in s.selectedIds } == true,
                                    onToggle = { if (id != null) vm.toggleItem(id) },
                                    onRequestDelete = { deleteId -> pendingDeleteId = deleteId },
                                    vm = vm
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDeleteId?.let { deleteId ->
        StudentConfirmDialog(
            title = "删除商品",
            message = "确定要从购物车删除这件商品吗？",
            confirmText = "删除",
            onConfirm = {
                vm.remove(deleteId)
                pendingDeleteId = null
            },
            onDismiss = { pendingDeleteId = null }
        )
    }
}

@Composable
private fun CartItemRow(
    item: CartVO,
    selected: Boolean,
    onToggle: () -> Unit,
    onRequestDelete: (Long) -> Unit,
    vm: CartViewModel
) {
    val qty = item.quantity ?: 0
    val subtotal = (item.price ?: 0.0) * qty
    StudentCard(onClick = onToggle, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = selected,
                onCheckedChange = { onToggle() },
                modifier = Modifier.align(Alignment.CenterVertically)
            )
            DishImage(
                imageUrl = item.image,
                dishId = item.dishId,
                contentDescription = item.dishName,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.dishName ?: "未命名菜品",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.stallName ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = CanteenTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "单价 ¥${formatMoney(item.price)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CanteenTextSecondary
                )
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "小计",
                        style = MaterialTheme.typography.labelSmall,
                        color = CanteenTextSecondary
                    )
                    Text(
                        text = "¥${formatMoney(subtotal)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = StudentPrimary
                    )
                }
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                IconButton(onClick = { item.id?.let(onRequestDelete) }) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "删除商品",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        onClick = {
                            item.dishId?.let { dishId ->
                                if (qty <= 1) {
                                    item.id?.let { vm.remove(it) }
                                } else {
                                    vm.updateQuantity(dishId, qty - 1)
                                }
                            }
                        },
                        shape = CircleShape,
                        color = CanteenLightOrange,
                        contentColor = StudentPrimary,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Remove, contentDescription = "减少", modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(
                        text = "$qty",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(28.dp)
                    )
                    Surface(
                        onClick = {
                            item.dishId?.let { vm.updateQuantity(it, qty + 1) }
                        },
                        shape = CircleShape,
                        color = StudentPrimary,
                        contentColor = Color.White,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Add, contentDescription = "增加", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
