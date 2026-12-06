package com.example.svecs.search.logic

import com.example.svecs.category.model.Category
import com.example.svecs.catalogue.logic.ProductImage
import com.example.svecs.catalogue.logic.Promotion
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SearchResult(
    val productId : Int,
    val productName : String,
    @SerialName("Category")
    val category : Category,
    val quantity : Int,
    val price : Double,
    @SerialName("ProductImage")
    val productImage: ProductImage?,
    @SerialName("Promotion")
    val promotion: Promotion?
)
