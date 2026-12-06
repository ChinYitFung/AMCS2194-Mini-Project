package com.example.svecs.category.model

import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val categoryId : Int,
    val categoryName : String
)
