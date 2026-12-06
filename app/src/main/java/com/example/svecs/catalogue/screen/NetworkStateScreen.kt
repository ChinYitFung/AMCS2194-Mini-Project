package com.example.svecs.catalogue.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.svecs.R
import com.example.svecs.network.enumerator.NetworkState
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme

@Composable
fun NetworkOfflineScreen(
    // Notes:
    // - 'Modifier' should be the first optional modifier.
    // - 'Modifier' should have the default 'Modifier' without any extension functions.
    modifier : Modifier = Modifier,
    networkState : NetworkState = NetworkState.OFFLINE,
    onRetry : () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp),
        //.padding(innerPadding)
        //.padding(8.dp),
        // Note: Remember to use 'verticalArrangement' to sort things vertically on 'Column'.
        verticalArrangement = Arrangement.Center,    // Arrangement for vertical
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painterResource(R.drawable.outline_wifi_off_24),
            contentDescription = "Sorry"
        )
        // Displays an error screen whenever there is an error
        Text(textAlign = TextAlign.Center, text = networkState.networkStateMsg)
        Text(textAlign = TextAlign.Center, text = networkState.solution)
        // Adds a retry button
        Button(
            onClick = {
                onRetry()
            }
        ) {
            Text("Retry")
        }
    }
}

@Preview(showBackground = true, name = "Offline screen - Light theme")
@Composable
fun Preview_NetworkOfflineScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        NetworkOfflineScreen(
            networkState = NetworkState.OFFLINE,
            onRetry = {}
        )
    }
}

@Preview(showBackground = true, name = "Offline screen - Dark theme")
@Composable
fun Preview_NetworkOfflineScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        NetworkOfflineScreen(
            networkState = NetworkState.OFFLINE,
            onRetry = {}
        )
    }
}