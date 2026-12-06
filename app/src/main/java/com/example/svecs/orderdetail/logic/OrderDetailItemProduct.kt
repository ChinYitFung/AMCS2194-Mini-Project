package com.example.svecs.orderdetail.logic

import com.example.svecs.productimage.model.ProductImage
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("Product")
data class OrderDetailItemProduct(
    val productName: String,
    // For product's image
    @SerialName("ProductImage")
    val productImage: ProductImage?
)
