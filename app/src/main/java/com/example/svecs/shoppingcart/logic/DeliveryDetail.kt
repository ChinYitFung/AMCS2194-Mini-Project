package com.example.svecs.shoppingcart.logic

import kotlinx.serialization.Serializable

@Serializable
data class DeliveryDetail(
    val customerId : Int,
    val customerName : String,
    val customerAddress : String,
    val telephoneNumber: String,
    val emailAddress: String
) {
}
