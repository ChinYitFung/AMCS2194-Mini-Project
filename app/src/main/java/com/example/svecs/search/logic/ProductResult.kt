package com.example.svecs.search.logic

import com.example.svecs.category.model.Category
import com.example.svecs.catalogue.logic.ProductImage
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductResult(
    val productName : String,
    @SerialName("Category")
    val category : Category,
    val quantity : Int,
    val price : Double,
    @SerialName("ProductImage")
    val productImage: ProductImage?
)
