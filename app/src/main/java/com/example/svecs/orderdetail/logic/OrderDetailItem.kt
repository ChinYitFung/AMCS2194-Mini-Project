package com.example.svecs.orderdetail.logic

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("OrderDetail")
data class OrderDetailItem(
    val orderId : Int,
    val productId : Int,
    val quantity : Int,
    val price : Double,
    val discountPercentage: Double?,
    // For product
    @SerialName("Product")
    val product: OrderDetailItemProduct
)
