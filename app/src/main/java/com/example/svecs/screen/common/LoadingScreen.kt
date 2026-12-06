package com.example.svecs.screen.common

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme

@Composable
fun LoadingScreen(
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier//.fillMaxSize()
    ) {
        CircularProgressIndicator()
    }
}

@Preview(showBackground = true, name = "Error screen - Light theme")
@Composable
fun Preview_LoadingScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        LoadingScreen()
    }
}

@Preview(showBackground = true, name = "Error screen - Dark theme")
@Composable
fun Preview_LoadingScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        SingleVendorECommerceSystemTheme {
            LoadingScreen()
        }
    }
}

