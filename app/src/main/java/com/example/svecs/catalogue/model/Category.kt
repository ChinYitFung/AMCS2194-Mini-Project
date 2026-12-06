package com.example.svecs.catalogue.model

import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val categoryId : Int,
    val categoryName : String
)
