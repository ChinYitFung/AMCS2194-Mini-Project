package com.example.svecs.productimage.style

import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter

fun outOfStockColorFilter() : ColorFilter {
    return ColorFilter.tint(color = Color.LightGray, blendMode = BlendMode.Darken)
}