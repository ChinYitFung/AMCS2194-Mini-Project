package com.example.svecs.shoppingcart.model

import kotlinx.serialization.Serializable

@Serializable
data class ShoppingCart(
    val productId: Int,
    val customerId: Int,    // Note: Default values, such as (= 1) will cause 'not-null' constraint violation!!!
    val quantity: Int
) {
}