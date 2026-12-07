package com.example.svecs.shoppingcart.logic

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("Product")
data class ShoppingCartItem(
    val productId: Int,
    val quantity: Int,
    @SerialName("Product")
    val product: ShoppingCartProductDetail,
    @SerialName("Customer")
    val customer: ShoppingCartCustomer
)
