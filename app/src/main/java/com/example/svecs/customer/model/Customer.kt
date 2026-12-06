package com.example.svecs.customer.model

import kotlinx.serialization.Serializable

@Serializable
data class Customer(
    val customerId : Int,
    val customerName : String,
    val customerAddress : String,
    val telephoneNum: String,
    val emailAddress: String,
    val username : String,
    val password : String
) {
}
