package com.example.svecs.shoppingcart.data

import com.example.svecs.data.ChiliSauceA
import com.example.svecs.data.JohnDoe
import com.example.svecs.shoppingcart.model.ShoppingCart

object ShoppingCartCustomer1 {
    val shoppingCartA = ShoppingCart(
        productId = ChiliSauceA.product.productId,
        quantity = 8,
        customerId = JohnDoe.customer.customerId
    )
    val shoppingCarts = listOf(
        shoppingCartA
    )
}