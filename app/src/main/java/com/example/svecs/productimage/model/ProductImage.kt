package com.example.svecs.productimage.model

import kotlinx.serialization.Serializable

@Serializable
class ProductImage(
    val productId : Int,
    val imageBytes : String
) {
}