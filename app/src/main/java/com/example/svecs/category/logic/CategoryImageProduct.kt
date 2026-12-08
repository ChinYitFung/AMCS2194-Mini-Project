package com.example.svecs.category.logic

import com.example.svecs.productimage.model.ProductImage
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("Product")
data class CategoryImageProduct(
    val productId : Int,
    val categoryId: Int,
    @SerialName("ProductImage")
    val productImage: ProductImage?
)
