package com.example.svecs.product.model

import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val productId : Int,
    val productName : String,
    val productDescription: String?,
    val quantity : Int,
    val price : Double,
    val categoryId : Int
)
