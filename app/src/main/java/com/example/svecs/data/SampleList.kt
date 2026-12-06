package com.example.svecs.data

import com.example.svecs.category.data.ChiliSauce
import com.example.svecs.search.logic.SearchResult

object SampleList {
    val categories = listOf(
        ChiliSauce.category
    )
    val searchResults = listOf(
        // Chili Sauce A
        SearchResult(
            productId = ChiliSauceA.product.productId,
            productName = ChiliSauceA.product.productName,
            productDescription = ChiliSauceA.product.productDescription,
            category = ChiliSauceA.category.category,
            quantity = ChiliSauceA.product.quantity,
            price = ChiliSauceA.product.price,
            productImage = ChiliSauceA.productImage,
            promotion = ChiliSauceA.promotion
        ),
        // Chili Sauce B
        SearchResult(
            productId = ChiliSauceB.product.productId,
            productName = ChiliSauceB.product.productName,
            productDescription = ChiliSauceB.product.productDescription,
            category = ChiliSauceB.category.category,
            quantity = ChiliSauceB.product.quantity,
            price = ChiliSauceB.product.price,
            productImage = ChiliSauceB.productImage,
            promotion = ChiliSauceB.promotion
        ),
        // Chili Sauce C
        SearchResult(
            productId = ChiliSauceC.product.productId,
            productName = ChiliSauceC.product.productName,
            productDescription = ChiliSauceC.product.productDescription,
            category = ChiliSauceC.category.category,
            quantity = ChiliSauceC.product.quantity,
            price = ChiliSauceC.product.price,
            productImage = ChiliSauceC.productImage,
            promotion = ChiliSauceC.promotion
        )
    )
}