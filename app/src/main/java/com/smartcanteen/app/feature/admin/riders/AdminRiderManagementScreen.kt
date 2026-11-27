package com.smartcanteen.app.feature.admin.riders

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

@Composable
fun AdminRiderManagementScreen(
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
                label = { Text("配送员档案") }
            )
            FilterChip(
                selected = selected == 1,
                onClick = { selected = 1 },
                label = { Text("配送调度") }
            )
        }
        if (selected == 0) {
            AdminRiderScreen(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        } else {
            AdminDeliveryScreen(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }
    }
}
