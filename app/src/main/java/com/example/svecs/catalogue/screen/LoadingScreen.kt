package com.example.svecs.catalogue.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme

@Composable
fun LoadingScreen() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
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

