package com.example.svecs.shoppingcart.logic

import com.example.svecs.catalogue.logic.Customer
import com.example.svecs.search.logic.SearchResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ShoppingCartItem(
    val productId: Int,
    val quantity: Int,
    @SerialName("Product")
    val product: SearchResult,
    @SerialName("Customer")
    val customer: Customer
)
