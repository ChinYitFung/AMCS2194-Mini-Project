package com.example.svecs.order.model

import kotlinx.serialization.Serializable

@Serializable
data class Order(
    val orderId : Int,
    val customerId : Int,
    val customerName : String,
    val customerAddress : String,
    val telephoneNum : String,
    val emailAddress : String,
    val orderStatus : String
) {
}