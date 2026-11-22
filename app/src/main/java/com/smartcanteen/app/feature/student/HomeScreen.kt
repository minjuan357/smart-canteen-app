package com.smartcanteen.app.feature.student

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** 学生端首页：欢迎语 + 快捷入口 */
@Composable
fun HomeScreen(onGoOrder: () -> Unit, onGoProfile: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text("🍚", style = MaterialTheme.typography.displayLarge)
        Text("智慧校园食堂", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "在线点餐 · 自取堂食配送 · 校园配送员送达",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(24.dp))
        Card(onClick = onGoOrder, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("🍽️", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.width(16.dp))
                Text("开始点餐", style = MaterialTheme.typography.titleMedium)
            }
        }
        Card(onClick = onGoProfile, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("👤", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.width(16.dp))
                Text("我的钱包与服务", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
