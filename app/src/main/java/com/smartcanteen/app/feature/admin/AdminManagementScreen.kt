package com.smartcanteen.app.feature.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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

@Composable
fun AdminManagementScreen(
    modifier: Modifier = Modifier
) {
    var selected by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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
            else -> AdminRiderManagementScreen(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }
    }
}
