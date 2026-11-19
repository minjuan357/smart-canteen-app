package com.smartcanteen.app.feature.student.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** 「我的」主页：功能入口列表 */
@Composable
fun ProfileScreen(
    nickname: String = "同学",
    onOpenWallet: () -> Unit,
    onOpenCoupon: () -> Unit,
    onOpenComplaint: () -> Unit,
    onOpenMessage: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(20.dp)) {
                Text("👤", style = MaterialTheme.typography.displayMedium)
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(nickname, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("智慧校园食堂用户", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Text("功能", style = MaterialTheme.typography.titleMedium)

        EntryCard("💰", "我的钱包", "余额 / 流水 / 充值", onOpenWallet)
        EntryCard("🎟️", "优惠券", "领券中心 / 我的券", onOpenCoupon)
        EntryCard("📝", "投诉建议", "提交投诉 / 查看进度", onOpenComplaint)
        EntryCard("🔔", "消息中心", "订单 / 配送通知", onOpenMessage)
    }
}

@Composable
private fun EntryCard(icon: String, title: String, subtitle: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text(icon, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("›", style = MaterialTheme.typography.titleLarge)
        }
    }
}
