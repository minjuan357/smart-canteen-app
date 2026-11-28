package com.smartcanteen.app.feature.delivery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartcanteen.app.core.network.UiResult
import com.smartcanteen.app.feature.common.EmptyBellArt
import com.smartcanteen.app.feature.common.EmptyStateCard
import com.smartcanteen.app.feature.common.GroupCard
import com.smartcanteen.app.feature.common.ProfileHero
import com.smartcanteen.app.feature.common.SectionHeader
import com.smartcanteen.app.feature.common.StatusTag
import com.smartcanteen.app.feature.common.TagTone
import com.smartcanteen.app.feature.common.ThinDivider

/** 配送员档案 + 校园钱包：跑腿费结算后可直接看到余额和 type=4 流水 */
@Composable
fun RiderProfileScreen(vm: RiderViewModel, modifier: Modifier = Modifier) {
    val profileState by vm.profile.collectAsState()
    val walletState by vm.wallet.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = "我的",
            subtitle = "勤工助学 · 校园配送员",
            trailing = {
                TextButton(onClick = { vm.loadProfile(); vm.loadWallet() }) {
                    Text("刷新")
                }
            }
        )

        when (val s = profileState) {
            UiResult.Loading -> RiderInlineLoading()
            is UiResult.Error -> RiderInlineError(s.message) { vm.loadProfile() }
            is UiResult.Success -> {
                val rider = s.data
                ProfileHero(
                    avatarText = "骑",
                    name = rider.name ?: "校园配送员",
                    subtitle = "账号 ${rider.username ?: "—"} · 编号 ${rider.id ?: "—"}"
                ) {
                    StatusTag(
                        text = if (rider.status == 1) "在岗" else "已停用",
                        tone = if (rider.status == 1) TagTone.TEAL else TagTone.GRAY
                    )
                }

                GroupCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("手机号", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = rider.phone ?: "—",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        SectionHeader(
            title = "校园钱包",
            subtitle = "跑腿费由平台担保，送达后结算（流水 type=4）"
        )

        when (val s = walletState) {
            UiResult.Loading -> RiderInlineLoading()
            is UiResult.Error -> RiderInlineError(s.message) { vm.loadWallet() }
            is UiResult.Success -> {
                val wallet = s.data
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("余额（元）", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = String.format("%.2f", wallet.balance ?: 0.0),
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                val incomeRecords = wallet.records?.list.orEmpty().filter { it.type == 4 }
                Text(
                    text = "跑腿费流水",
                    style = MaterialTheme.typography.titleMedium
                )
                if (incomeRecords.isEmpty()) {
                    EmptyStateCard(
                        title = "暂无跑腿费流水",
                        description = "确认送达后，每单 2 元跑腿费会结算到这里"
                    )
                } else {
                    GroupCard {
                        incomeRecords.take(10).forEachIndexed { index, record ->
                            if (index > 0) {
                                Spacer(Modifier.height(10.dp))
                                ThinDivider()
                                Spacer(Modifier.height(10.dp))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = record.description ?: "跑腿费收入",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "${record.refOrderNo ?: "—"} · ${record.createTime ?: ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "+¥${String.format("%.2f", record.amount ?: 0.0)}",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 后端暂无配送员消息接口，展示真实空状态 + 灰色插画，不放假数据、不留突兀横线 */
@Composable
fun RiderMessageScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(title = "消息", subtitle = "配送任务通知")
        EmptyStateCard(
            title = "暂无新消息",
            description = "抢单成功、确认送达后，站内消息会在这里提醒",
            icon = { EmptyBellArt() }
        )
    }
}

@Composable
private fun RiderInlineLoading() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun RiderInlineError(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(message, color = MaterialTheme.colorScheme.error)
        TextButton(onClick = onRetry) { Text("重试") }
    }
}
