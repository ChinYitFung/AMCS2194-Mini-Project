package com.example.svecs.catalogue.data.search

import com.example.svecs.catalogue.data.category.ChiliSauce
import com.example.svecs.catalogue.data.product.ChiliSauceA
import com.example.svecs.catalogue.logic.search.product.Product
import com.example.svecs.catalogue.logic.Promotion

object SearchResults {
    val chiliSauceA = Product(
        productId = ChiliSauceA.product.productId,
        productName = ChiliSauceA.product.productName,
        category = ChiliSauce.category,
        quantity = ChiliSauceA.product.quantity,
        price = ChiliSauceA.product.price,
        productImage = null,
        promotion = Promotion(
            discountPercentage = ChiliSauceA.promotion.discountPercentage,
            startDate = ChiliSauceA.promotion.startDate,
            endDate = ChiliSauceA.promotion.endDate
        )
    )
}