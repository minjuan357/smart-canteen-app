package com.smartcanteen.app.feature.student.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.core.model.WalletRecordVO
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.student.common.SectionTitle
import com.smartcanteen.app.feature.student.common.StudentCard
import com.smartcanteen.app.feature.student.common.StudentEmptyState
import com.smartcanteen.app.feature.student.common.StudentError
import com.smartcanteen.app.feature.student.common.StudentLoading
import com.smartcanteen.app.feature.student.common.StudentTopBar
import com.smartcanteen.app.feature.student.common.formatMoney
import com.smartcanteen.app.feature.student.common.formatTime
import com.smartcanteen.app.theme.CanteenError
import com.smartcanteen.app.theme.CanteenLightOrange
import com.smartcanteen.app.theme.CanteenSuccess
import com.smartcanteen.app.theme.CanteenTextPrimary
import com.smartcanteen.app.theme.CanteenTextSecondary
import com.smartcanteen.app.theme.StudentPrimary
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(container: AppContainer, onBack: () -> Unit) {
    val vm: WalletViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = WalletViewModel(container) as T
        }
    )
    val state by vm.uiState.collectAsState()
    val message by vm.message.collectAsState()
    val recharging by vm.recharging.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showRecharge by remember { mutableStateOf(false) }
    var amountInput by remember { mutableStateOf("") }
    val parsedAmount = amountInput.toDoubleOrNull()
    val amountValid = parsedAmount != null && parsedAmount > 0
    val amountInvalid = amountInput.isNotBlank() && !amountValid

    LaunchedEffect(Unit) { vm.load() }
    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            showRecharge = false
            amountInput = ""
            vm.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { StudentTopBar(title = "我的钱包", onBack = onBack) }
    ) { padding ->
        when (val s = state) {
            WalletUiState.Loading -> StudentLoading(Modifier.fillMaxSize().padding(padding))

            is WalletUiState.Error -> StudentError(
                message = s.message,
                onRetry = { vm.load() },
                modifier = Modifier.fillMaxSize().padding(padding)
            )

            is WalletUiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = CanteenLightOrange,
                            contentColor = CanteenTextPrimary,
                            shadowElevation = 4.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "钱包余额（元）",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                                Text(
                                    text = formatMoney(s.balance),
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Button(
                                    onClick = { showRecharge = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = StudentPrimary
                                    )
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("充值")
                                }
                            }
                        }
                    }

                    item {
                        SectionTitle(
                            title = "流水记录",
                            subtitle = "共 ${s.records.size} 笔"
                        )
                    }

                    if (s.records.isEmpty()) {
                        item {
                            StudentEmptyState(
                                icon = Icons.Filled.AccountBalanceWallet,
                                title = "暂无流水记录",
                                description = "充值或消费后会在这里显示",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )
                        }
                    } else {
                        items(s.records) { record -> RecordRow(record) }
                    }
                }
            }
        }
    }

    if (showRecharge) {
        AlertDialog(
            onDismissRequest = { if (!recharging) showRecharge = false },
            title = { Text("钱包充值") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it },
                        label = { Text("金额（元）") },
                        placeholder = { Text("例如 20.00") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        isError = amountInvalid,
                        enabled = !recharging,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "常用金额",
                        style = MaterialTheme.typography.bodySmall,
                        color = CanteenTextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(10, 20, 50, 100).forEach { amount ->
                            FilterChip(
                                selected = amountInput == amount.toString(),
                                onClick = { amountInput = amount.toString() },
                                enabled = !recharging,
                                label = { Text("¥$amount") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (amountInvalid) {
                        Text(
                            text = "请输入大于 0 的有效金额",
                            style = MaterialTheme.typography.bodySmall,
                            color = CanteenError
                        )
                    }
                    if (recharging) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "正在充值，请稍候...",
                                style = MaterialTheme.typography.bodySmall,
                                color = CanteenTextSecondary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { parsedAmount?.let { vm.recharge(it) } },
                    enabled = amountValid && !recharging
                ) { Text(if (recharging) "充值中..." else "确认充值") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        amountInput = ""
                        showRecharge = false
                    },
                    enabled = !recharging
                ) { Text("取消") }
            }
        )
    }
}

@Composable
private fun RecordRow(record: WalletRecordVO) {
    // 类型来自后端：1=充值，2=消费；不能仅凭金额正负猜测交易含义。
    val isRecharge = record.type == 1
    val isConsume = record.type == 2
    val label = when (record.type) {
        1 -> "充值"
        2 -> "消费"
        else -> "其他"
    }
    val icon: ImageVector = if (isConsume) Icons.Filled.ShoppingCart else Icons.Filled.AccountBalanceWallet
    val amountColor = when {
        isRecharge -> CanteenSuccess
        isConsume -> CanteenError
        else -> CanteenTextSecondary
    }
    val sign = when (record.type) {
        1 -> "+"
        2 -> "-"
        else -> ""
    }

    StudentCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (isRecharge) Color(0xFFE8F7EE) else CanteenLightOrange,
                contentColor = amountColor
            ) {
                Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = record.description ?: "—",
                    style = MaterialTheme.typography.bodySmall,
                    color = CanteenTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatTime(record.createTime),
                    style = MaterialTheme.typography.labelSmall,
                    color = CanteenTextSecondary
                )
            }
            Text(
                text = "$sign${formatMoney(abs(record.amount ?: 0.0))}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = amountColor
            )
        }
    }
}
