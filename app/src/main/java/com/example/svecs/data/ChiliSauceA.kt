package com.example.svecs.data

import com.example.svecs.category.data.ChiliSauce
import com.example.svecs.product.model.Product
import com.example.svecs.promotion.model.Promotion
import kotlinx.datetime.LocalDate

object ChiliSauceA {
    val product = Product(
        productId = 1,
        productName = "Chili Sauce A",
        productDescription = "Chili",
        //productDescription = "The quick brown fox jumps over the lazy dog.",
        quantity = 12,
        price = 20.00,
        categoryId = 1
        )
    val category = ChiliSauce
    val promotion = Promotion(
        1, 0.8,
        LocalDate(2026, 11, 18),
        LocalDate(2026, 12, 18)
    )
    val productImage = null
}