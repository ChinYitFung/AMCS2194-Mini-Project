package com.example.singlevendore_commercesystem.payment

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.graphics.Color


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptDetails() {
    val paymentDetails = listOf("Item", "Quantity", "Payment\nMethod ", "Subtotal ", "SST ", "Date ", "Time ", "Status ", "Admin Remarks ")

    Scaffold(
        topBar = {
            TopAppBar(
                colors = topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                title = {
                    Text("Details")
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
        ) {
            Text(
                modifier = Modifier.padding(vertical = 20.dp, horizontal = 15.dp),
                text = "(Grand total here)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            paymentDetails.forEach { detail ->
                HorizontalDivider(
                    color = Color.LightGray,
                    thickness = 1.dp
                )
                Row(
                    modifier = Modifier
                        .padding(
                            vertical = 10.dp,
                            horizontal = 15.dp
                        )
                ) {
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun ReceiptDetails_Preview() {
    ReceiptDetails()
}