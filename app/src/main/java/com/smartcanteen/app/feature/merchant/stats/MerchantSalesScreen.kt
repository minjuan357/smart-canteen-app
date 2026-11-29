package com.smartcanteen.app.feature.merchant.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartcanteen.app.feature.common.MetricCard
import com.smartcanteen.app.feature.common.SectionHeader

@Composable
fun MerchantSalesScreen(
    modifier: Modifier = Modifier,
    viewModel: MerchantSalesViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = "经营统计",
            subtitle = "演示数据 · 用趋势和排行快速掌握近期经营情况"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SalesRange.entries.forEach { range ->
                FilterChip(
                    selected = state.range == range,
                    onClick = { viewModel.onRangeChange(range) },
                    label = { Text(range.label) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(
                label = "营业额",
                value = "¥%.0f".format(state.revenue),
                modifier = Modifier.weight(1.35f)
            )
            MetricCard(
                label = "订单量",
                value = state.orderCount.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "客单价",
                value = "¥%.1f".format(state.averageOrderValue),
                modifier = Modifier.weight(1f)
            )
        }

        SalesTrendCard(
            points = state.trend,
            modifier = Modifier.fillMaxWidth()
        )

        SalesRankingCard(
            ranking = state.ranking,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SalesTrendCard(
    points: List<DailySalesPoint>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "销售趋势",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            SalesBarChart(
                points = points,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                points.forEach { point ->
                    Text(
                        text = point.label,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun SalesBarChart(
    points: List<DailySalesPoint>,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.surfaceVariant
    val maxAmount = (points.maxOfOrNull { it.amount } ?: 1.0).coerceAtLeast(1.0)

    Canvas(modifier = modifier) {
        val plotHeight = size.height - 14.dp.toPx()
        val slotWidth = size.width / points.size.coerceAtLeast(1)
        val barWidth = slotWidth * 0.5f
        val corner = CornerRadius(barWidth * 0.22f, barWidth * 0.22f)

        repeat(4) { index ->
            val y = plotHeight * index / 3f
            drawLine(
                color = grid,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        points.forEachIndexed { index, point ->
            val ratio = (point.amount / maxAmount).toFloat()
            val height = plotHeight * ratio.coerceAtLeast(0.08f)
            val left = slotWidth * index + (slotWidth - barWidth) / 2f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(primary, primary.copy(alpha = 0.32f))
                ),
                topLeft = Offset(left, plotHeight - height),
                size = Size(barWidth, height),
                cornerRadius = corner
            )
            drawCircle(
                color = primary,
                radius = 3.5.dp.toPx(),
                center = Offset(left + barWidth / 2f, plotHeight - height)
            )
        }
    }
}

@Composable
private fun SalesRankingCard(
    ranking: List<DishSalesRank>,
    modifier: Modifier = Modifier
) {
    val maxSold = ranking.maxOfOrNull { it.soldCount }?.coerceAtLeast(1) ?: 1
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "热销排行",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            ranking.forEachIndexed { index, item ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = if (index < 3) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Text(
                                text = "${index + 1}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = item.name,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "${item.soldCount} 份",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = CircleShape
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(item.soldCount.toFloat() / maxSold)
                                .height(6.dp)
                                .background(
                                    color = if (index < 3) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                    },
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }
        }
    }
}
