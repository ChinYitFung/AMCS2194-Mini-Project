package com.example.svecs.catalogue.logic.product

import com.example.svecs.catalogue.model.Category
import com.example.svecs.catalogue.logic.ProductImage
import com.example.svecs.catalogue.logic.Promotion
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val productId : Int,
    val productName : String,
    val productDescription : String?,
    @SerialName("Category")
    val category : Category,
    val quantity : Int,
    val price : Double,
    @SerialName("ProductImage")
    val productImage: ProductImage?,
    @SerialName("Promotion")
    val promotion: Promotion?
)
