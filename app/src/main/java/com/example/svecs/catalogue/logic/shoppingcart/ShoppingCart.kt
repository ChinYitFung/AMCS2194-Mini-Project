package com.example.svecs.catalogue.logic.shoppingcart

import com.example.svecs.catalogue.logic.Customer
import com.example.svecs.catalogue.logic.search.product.Product
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ShoppingCart(
    val productId: Int,
    val quantity: Int,
    @SerialName("Product")
    val product: Product,
    @SerialName("Customer")
    val customer: Customer
)
