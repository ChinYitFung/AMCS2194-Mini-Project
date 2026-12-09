package com.example.svecs.product.logic

import kotlinx.serialization.Serializable

@Serializable
data class InsertProductPayload(
    val productName: String,
    val productDescription: String?,
    val quantity: Int,
    val price: Double,
    val categoryId: Int?
)
