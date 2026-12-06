package com.example.svecs.order.model

import kotlinx.serialization.Serializable

@Serializable
data class OrderDetail(
    val orderId: Int,
    val productId : Int,
    val quantity: Int,
    val price: Double,
    val discountPercentage: Double?
)
