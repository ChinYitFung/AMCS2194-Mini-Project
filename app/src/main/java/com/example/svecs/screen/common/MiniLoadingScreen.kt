package com.example.svecs.screen.common

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MiniLoadingScreen() {
    Card {
        LoadingScreen(
            modifier = Modifier.padding(32.dp)
        )
    }
}