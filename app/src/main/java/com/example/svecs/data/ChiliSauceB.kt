package com.example.svecs.data

import com.example.svecs.category.data.ChiliSauce
import com.example.svecs.product.model.Product

object ChiliSauceB {
    val product = Product(
        productId = 2,
        productName = "Chili Sauce B",
        productDescription = "Chili Sauce.",
        quantity = 15,
        price = 80.0,
        categoryId = 1
    )
    val category = ChiliSauce
    val promotion = null
    val productImage = null
}