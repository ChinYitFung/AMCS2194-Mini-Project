package com.example.svecs.product.logic

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("Product")
data class FormProductImage(
    val productId : Int,
    val imageBytes : String
)
