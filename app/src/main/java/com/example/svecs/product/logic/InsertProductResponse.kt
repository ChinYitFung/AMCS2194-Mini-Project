package com.example.svecs.product.logic

import kotlinx.serialization.Serializable

@Serializable
data class InsertProductResponse(
    val productId: Int
)
