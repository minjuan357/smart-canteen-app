package com.smartcanteen.app.feature.admin.dashboard

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AdminTrendPoint(
    val label: String,
    val orderCount: Int
)

data class AdminTodo(
    val title: String,
    val description: String,
    val count: Int,
    val tone: AdminTodoTone
)

enum class AdminTodoTone {
    WARNING,
    INFO
}

data class AdminDashboardUiState(
    val gmv: Double,
    val orderCount: Int,
    val userCount: Int,
    val pendingStallCount: Int,
    val trend: List<AdminTrendPoint>,
    val todos: List<AdminTodo>
)

class AdminDashboardViewModel : ViewModel() {
    private val state = MutableStateFlow(
        AdminDashboardUiState(
            gmv = 28640.0,
            orderCount = 1286,
            userCount = 892,
            pendingStallCount = 3,
            trend = listOf(
                AdminTrendPoint("11/18", 168),
                AdminTrendPoint("11/19", 192),
                AdminTrendPoint("11/20", 157),
                AdminTrendPoint("11/21", 236),
                AdminTrendPoint("11/22", 218),
                AdminTrendPoint("11/23", 265),
                AdminTrendPoint("今天", 241)
            ),
            todos = listOf(
                AdminTodo(
                    title = "档口审核",
                    description = "有新的校园档口等待审核",
                    count = 3,
                    tone = AdminTodoTone.WARNING
                ),
                AdminTodo(
                    title = "用户管理",
                    description = "检测到 2 个异常登录账号",
                    count = 2,
                    tone = AdminTodoTone.WARNING
                ),
                AdminTodo(
                    title = "投诉处理",
                    description = "1 条投诉等待升级处理",
                    count = 1,
                    tone = AdminTodoTone.INFO
                )
            )
        )
    )

    val uiState: StateFlow<AdminDashboardUiState> = state.asStateFlow()
}
