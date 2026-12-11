package com.example.svecs.productReview

import com.example.svecs.customer.model.Customer
import com.example.svecs.product.model.Product
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductReview(
    val starRating: Int = 0,
    val reviewDate: String = "",
    val comment: String = "",

    val customerId: Int? = null,
    val productId: Int? = null,

    @SerialName("Customer")
    val customer: Customer? = null,

    @SerialName("Product")
    val product: Product? = null
)

