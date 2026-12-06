package com.example.svecs.catalogue.model

import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val productId : Int,
    val productName : String,
    val productDescription: String?,
    val quantity : Int,
    val price : Double
)
