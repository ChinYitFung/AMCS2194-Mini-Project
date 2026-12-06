package com.example.svecs.screen.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.svecs.R
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme

@Composable
fun EmptyListScreen(
    modifier : Modifier = Modifier,
    title : String,
    subtitle : String? = null,
    onRefresh : () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.outline_info_24),
            contentDescription = title
        )
        Text(
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
            text = title
        )
        subtitle?.let {
            Text(
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                text = it
            )
        }
        Button(
            onClick = {
                onRefresh()
            }
        ) {
            Text("Refresh")
        }
    }
}

@Preview(showBackground = true, name = "Empty list screen - Light theme")
@Composable
fun Preview_EmptyListScreen_LightTheme() {
    SingleVendorECommerceSystemTheme() {
        EmptyListScreen(
            title = "No promotions available.",
            subtitle = "Do refresh to see if there is any.",
            onRefresh = {}
        )
    }
}

@Preview(showBackground = true, name = "Empty list screen - Dark theme")
@Composable
fun Preview_EmptyListScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        EmptyListScreen(
            title = "No promotions available.",
            subtitle = "Do refresh to see if there is any.",
            onRefresh = {}
        )
    }
}