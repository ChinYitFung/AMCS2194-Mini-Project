package com.example.svecs.shoppingcart.data

import com.example.svecs.category.data.ChiliSauce
import com.example.svecs.data.JohnDoe
import com.example.svecs.data.ChiliSauceA
import com.example.svecs.shoppingcart.logic.ShoppingCartCustomer
import com.example.svecs.catalogue.logic.Promotion
import com.example.svecs.search.logic.SearchResult
import com.example.svecs.shoppingcart.logic.ShoppingCartItem

object ShoppingCartCustomer1 {
    val shoppingCartA = ShoppingCartItem(
        productId = ChiliSauceA.product.productId,
        quantity = 8,
        product = SearchResult(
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
        ),
        customer = ShoppingCartCustomer(
            customerId = JohnDoe.customer.customerId
        ),
    )
    val shoppingCarts = listOf(
        shoppingCartA
    )
}