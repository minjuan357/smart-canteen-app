package com.smartcanteen.app.feature.student.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartcanteen.app.feature.student.common.SectionTitle
import com.smartcanteen.app.feature.student.common.StudentCard
import com.smartcanteen.app.theme.CanteenLightOrange
import com.smartcanteen.app.theme.CanteenTextSecondary
import com.smartcanteen.app.theme.StudentPrimary

/** 「我的」主页：真实昵称 + 统一 Material Icons 功能入口。 */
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
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StudentCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CanteenLightOrange,
                    contentColor = StudentPrimary
                ) {
                    Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.AccountCircle,
                            contentDescription = "用户头像",
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = nickname.ifBlank { "同学" },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "智慧校园食堂学生用户",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CanteenTextSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CanteenLightOrange,
                        contentColor = StudentPrimary
                    ) {
                        Text(
                            text = "学生端",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        SectionTitle(title = "功能服务")

        EntryCard(
            icon = Icons.Filled.AccountBalanceWallet,
            title = "我的钱包",
            subtitle = "余额 / 流水 / 充值",
            onClick = onOpenWallet
        )
        EntryCard(
            icon = Icons.Filled.ConfirmationNumber,
            title = "优惠券",
            subtitle = "领券中心 / 我的券",
            onClick = onOpenCoupon
        )
        EntryCard(
            icon = Icons.Filled.EditNote,
            title = "投诉建议",
            subtitle = "提交投诉 / 查看进度",
            onClick = onOpenComplaint
        )
        EntryCard(
            icon = Icons.Filled.Notifications,
            title = "消息中心",
            subtitle = "订单 / 配送通知",
            onClick = onOpenMessage
        )
    }
}

@Composable
private fun EntryCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    StudentCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = CanteenLightOrange,
                contentColor = StudentPrimary
            ) {
                Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CanteenTextSecondary
                )
            }
            Icon(
                Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = CanteenTextSecondary
            )
        }
    }
}
