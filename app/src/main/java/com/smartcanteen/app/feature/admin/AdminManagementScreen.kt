package com.smartcanteen.app.feature.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.smartcanteen.app.feature.admin.stalls.AdminStallScreen
import com.smartcanteen.app.feature.admin.riders.AdminRiderManagementScreen
import com.smartcanteen.app.feature.admin.users.AdminUserScreen
import com.smartcanteen.app.feature.admin.coupons.AdminCouponScreen
import com.smartcanteen.app.feature.admin.logs.AdminLogScreen
import com.smartcanteen.app.feature.admin.complaints.AdminComplaintScreen

@Composable
fun AdminManagementScreen(
    modifier: Modifier = Modifier
) {
    var selected by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        LazyRow(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selected == 0,
                        onClick = { selected = 0 },
                        label = { Text("用户管理") }
                    )
                    FilterChip(
                        selected = selected == 1,
                        onClick = { selected = 1 },
                        label = { Text("档口审核") }
                    )
                    FilterChip(
                        selected = selected == 2,
                        onClick = { selected = 2 },
                        label = { Text("配送员管理") }
                    )
                    FilterChip(
                        selected = selected == 3,
                        onClick = { selected = 3 },
                        label = { Text("优惠券") }
                    )
                    FilterChip(
                        selected = selected == 4,
                        onClick = { selected = 4 },
                        label = { Text("日志") }
                    )
                    FilterChip(
                        selected = selected == 5,
                        onClick = { selected = 5 },
                        label = { Text("投诉") }
                    )
                }
            }
        }
        when (selected) {
            0 -> AdminUserScreen(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            1 -> AdminStallScreen(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            2 -> AdminRiderManagementScreen(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            3 -> AdminCouponScreen(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            4 -> AdminLogScreen(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            else -> AdminComplaintScreen(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }
    }
}
