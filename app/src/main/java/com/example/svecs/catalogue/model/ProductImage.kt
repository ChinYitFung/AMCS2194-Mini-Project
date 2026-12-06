package com.example.svecs.catalogue.model

import kotlinx.serialization.Serializable

@Serializable
class ProductImage(
    val productId : Int,
    val imageBytes : String
) {
}