package com.example.svecs.catalogue.data.product

import com.example.svecs.catalogue.data.category.ChiliSauce
import com.example.svecs.catalogue.model.Product
import com.example.svecs.catalogue.model.Promotion
import kotlinx.datetime.LocalDate

object ChiliSauceA {
    val product = Product(
        productId = 1,
        productName = "Chili Sauce A",
        productDescription = "Chili",
        //productDescription = "The quick brown fox jumps over the lazy dog.",
        quantity = 12,
        price = 20.00
    )
    val promotion = Promotion(
        1, 0.8,
        LocalDate(2026, 11, 18),
        LocalDate(2026, 12, 18)
    )
    val details = com.example.svecs.catalogue.logic.product.Product(
        productId = product.productId,
        productName = product.productName,
        productDescription = product.productDescription,
        category = ChiliSauce.category,
        quantity = product.quantity,
        price = product.price,
        productImage = null,
        promotion = com.example.svecs.catalogue.logic.Promotion(
            discountPercentage = promotion.discountPercentage,
            startDate = promotion.startDate,
            endDate = promotion.endDate
        )
    )
}