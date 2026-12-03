package com.example.svecs.catalogue.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.svecs.R

// For displaying a membership's details
@Composable
fun MembershipCard() {
    ElevatedCard(
        modifier = Modifier
            .padding(8.dp)
            .height(204.192.dp)
            .width(324.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Spacer(modifier = Modifier
            .fillMaxWidth()
            .background(color = MaterialTheme.colorScheme.primary)
            .height(24.dp)
            .align(Alignment.End)
        )

        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "My membership",
                fontSize = MaterialTheme.typography.titleLarge.fontSize
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(R.drawable.outline_stars_24),
                    contentDescription = "Points you have earned")
                Spacer(modifier = Modifier.width(4.dp))
                // Displays the points earned by the member
                Text("0 points")
            }
        }
    }
}