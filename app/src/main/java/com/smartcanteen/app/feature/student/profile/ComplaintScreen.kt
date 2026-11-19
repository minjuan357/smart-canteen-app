package com.smartcanteen.app.feature.student.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class Complaint(val id: Long, val content: String, val status: String)

/** 投诉页：后端接口暂不可用，用本地模拟数据展示提交与进度 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintScreen(onBack: () -> Unit) {
    var complaints by remember {
        mutableStateOf(
            listOf(
                Complaint(1, "菜品分量不足", "处理中"),
                Complaint(2, "配送延迟", "已回复")
            )
        )
    }
    var showDialog by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("投诉建议") },
                navigationIcon = { TextButton(onClick = onBack) { Text("返回") } },
                actions = { TextButton(onClick = { showDialog = true }) { Text("提交") } }
            )
        }
    ) { padding ->
        if (complaints.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("暂无投诉记录", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(complaints) { c ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth().padding(16.dp)) {
                            Text(c.content, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text("状态：${c.status}", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("提交投诉") },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("投诉内容") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (input.isNotBlank()) {
                        complaints = complaints + Complaint(
                            System.currentTimeMillis(), input.trim(), "待处理"
                        )
                        input = ""
                        showDialog = false
                    }
                }) { Text("提交") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("取消") }
            }
        )
    }
}
