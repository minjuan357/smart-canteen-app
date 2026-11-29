package com.smartcanteen.app.feature.admin

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.smartcanteen.app.core.network.AppContainer
import com.smartcanteen.app.feature.admin.AdminRealDataScreen
import com.smartcanteen.app.feature.admin.dashboard.AdminDashboardScreen
import com.smartcanteen.app.feature.admin.analytics.AdminAnalyticsScreen
import com.smartcanteen.app.feature.admin.profile.AdminProfileScreen
import com.smartcanteen.app.feature.common.EmptyStateCard
import com.smartcanteen.app.theme.RoleTheme

private val adminTabs = listOf("总览", "管理", "统计", "真实接口", "我的")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScaffold(
    container: AppContainer,
    initialTab: Int = 0,
    onLogout: () -> Unit
) {
    RoleTheme(role = "ADMIN") {
        var selected by remember(initialTab) {
            mutableIntStateOf(initialTab.coerceIn(adminTabs.indices))
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("管理端 · ${adminTabs[selected]}") },
                    actions = {
                        TextButton(onClick = onLogout) {
                            Text("退出")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    adminTabs.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selected == index,
                            onClick = { selected = index },
                            icon = { AdminNavIcon(index) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            when (selected) {
                0 -> AdminDashboardScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )

                1 -> AdminManagementScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )

                2 -> AdminAnalyticsScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )

                3 -> AdminRealDataScreen(
                    container = container,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )

                4 -> AdminProfileScreen(
                    onLogout = onLogout,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )

                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    EmptyStateCard(
                        title = "${adminTabs[selected]}将在下一提交完成",
                        description = "演示数据占位；当前可使用「真实接口」页查看后端配送员档案。"
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminNavIcon(index: Int) {
    val color = LocalContentColor.current
    Canvas(modifier = Modifier.size(22.dp)) {
        val stroke = 2.dp.toPx()
        when (index) {
            0 -> {
                val cell = size.width * 0.32f
                val gap = size.width * 0.12f
                val start = (size.width - cell * 2 - gap) / 2f
                val positions = listOf(
                    Offset(start, start),
                    Offset(start + cell + gap, start),
                    Offset(start, start + cell + gap),
                    Offset(start + cell + gap, start + cell + gap)
                )
                positions.forEach { topLeft ->
                    drawRoundRect(
                        color = color,
                        topLeft = topLeft,
                        size = Size(cell, cell),
                        cornerRadius = CornerRadius(2.dp.toPx())
                    )
                }
            }

            1 -> {
                val left = 3.dp.toPx()
                val right = size.width - 3.dp.toPx()
                listOf(6.dp.toPx(), 11.dp.toPx(), 16.dp.toPx()).forEachIndexed { row, y ->
                    drawLine(
                        color = color,
                        start = Offset(left, y),
                        end = Offset(right, y),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round
                    )
                    val knobX = if (row % 2 == 0) size.width * 0.35f else size.width * 0.68f
                    drawCircle(color = color, radius = 2.dp.toPx(), center = Offset(knobX, y))
                }
            }

            2 -> {
                val baseline = size.height - 3.dp.toPx()
                val barWidth = 4.dp.toPx()
                listOf(9.dp, 15.dp, 12.dp).forEachIndexed { bar, heightDp ->
                    val height = heightDp.toPx()
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(
                            3.dp.toPx() + bar * (barWidth + 3.dp.toPx()),
                            baseline - height
                        ),
                        size = Size(barWidth, height),
                        cornerRadius = CornerRadius(barWidth / 2f)
                    )
                }
            }

            else -> {
                drawCircle(
                    color = color,
                    radius = 3.8.dp.toPx(),
                    center = Offset(size.width / 2f, 7.dp.toPx()),
                    style = Stroke(width = stroke)
                )
                drawArc(
                    color = color,
                    startAngle = 205f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(3.dp.toPx(), 11.dp.toPx()),
                    size = Size(size.width - 6.dp.toPx(), 9.dp.toPx()),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
    }
}
