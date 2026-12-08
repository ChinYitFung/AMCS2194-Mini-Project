package com.example.svecs.category.logic

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("Category")
data class CategoryImage(
    val categoryId: Int,
    val categoryName: String,
    @SerialName("Product")  // Remember to put this on every field
    val product: List<CategoryImageProduct?>
)
