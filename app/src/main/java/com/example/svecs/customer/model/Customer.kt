package com.example.svecs.customer.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Customer(
    val customerId: Int = 0,
    val customerName: String = "",
    val customerAddress: String = "",
    @SerialName("telephoneNumber")
    val telephoneNum: String = "",
    val emailAddress: String = "",
    val username: String = "",
    val password: String = ""
)

