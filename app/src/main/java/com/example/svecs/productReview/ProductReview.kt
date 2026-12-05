package com.example.svecs.productReview

import com.example.svecs.catalogue.model.Customer
import com.example.svecs.catalogue.model.Product
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductReview(
    val reviewDate: LocalDate,
    val starRating: Int,
    val comment: String,

    @SerialName("Customer")
    val customer: Customer? = null,

    @SerialName("Product")
    val product: Product? = null
)
