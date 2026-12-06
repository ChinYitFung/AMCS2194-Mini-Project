package com.example.svecs.catalogue.data.shoppingcart

import com.example.svecs.catalogue.data.category.ChiliSauce
import com.example.svecs.catalogue.data.customer.JohnDoe
import com.example.svecs.catalogue.data.product.ChiliSauceA
import com.example.svecs.catalogue.logic.Customer
import com.example.svecs.catalogue.logic.Promotion
import com.example.svecs.catalogue.logic.search.product.Product
import com.example.svecs.catalogue.logic.shoppingcart.ShoppingCart

object ShoppingCartCustomer1 {
    val shoppingCartA = ShoppingCart(
        productId = ChiliSauceA.product.productId,
        quantity = 8,
        product = Product(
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
        customer = Customer(
            customerId = JohnDoe.customer.customerId
        ),
    )
    val shoppingCarts = listOf(
        shoppingCartA
    )
}