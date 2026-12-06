package com.example.svecs.catalogue.model

import kotlinx.serialization.Serializable

@Serializable
data class Order(
    val orderId : Int,
    val customerId : Int,
    val customerAddress : String,
    val telephoneNum : String,
    val emailAddress : String,
    val orderStatus : String
) {
}