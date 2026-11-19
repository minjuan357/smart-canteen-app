package com.smartcanteen.app.feature.student.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class Message(val id: Long, val title: String, val content: String, val time: String)

/** 消息中心：后端接口暂不可用，用本地模拟数据展示 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageScreen(onBack: () -> Unit) {
    val messages = listOf(
        Message(1, "订单已接单", "您的配送订单已被校园配送员接单，请留意送达通知。", "今天 12:30"),
        Message(2, "优惠提醒", "满20减5优惠券已发放，快去使用吧！", "今天 09:00"),
        Message(3, "系统公告", "食堂新增冬季热饮窗口，欢迎品尝。", "昨天 18:00")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("消息中心") },
                navigationIcon = { TextButton(onClick = onBack) { Text("返回") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { m ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(m.title, fontWeight = FontWeight.Bold)
                            Text(m.time, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(m.content, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
