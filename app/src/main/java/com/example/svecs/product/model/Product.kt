package com.example.svecs.product.model

import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val productId: Int = 0,
    val productName: String = "",
    val productDescription: String? = null,
    val quantity: Int = 0,
    val price: Double = 0.0,
    val categoryId: Int = 0
)

