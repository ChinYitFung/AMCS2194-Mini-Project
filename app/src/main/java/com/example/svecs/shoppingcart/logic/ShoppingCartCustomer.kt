package com.example.svecs.shoppingcart.logic

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("Customer")
data class ShoppingCartCustomer(
    val customerId : Int
)
