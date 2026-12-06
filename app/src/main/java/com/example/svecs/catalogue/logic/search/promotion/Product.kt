package com.example.svecs.catalogue.logic.search.promotion

import com.example.svecs.catalogue.model.Category
import com.example.svecs.catalogue.logic.ProductImage
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val productName : String,
    @SerialName("Category")
    val category : Category,
    val quantity : Int,
    val price : Double,
    @SerialName("ProductImage")
    val productImage: ProductImage?
)
