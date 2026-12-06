package com.example.svecs.shoppingcart.model

import kotlinx.serialization.Serializable

@Serializable
data class ShoppingCart(
    val productId: Int,
    val customerId: Int = 1,
    val quantity: Int
) {
}