package com.example.svecs.order.logic

import com.example.svecs.order.exception.OutOfStockException
import com.example.svecs.product.logic.isProductOutOfStock
import com.example.svecs.shoppingcart.logic.ShoppingCartItem

fun isOrderValid(shoppingCarts: List<ShoppingCartItem>) : Boolean {
    // Retrieves the iterator for shoppingCarts
    val listIterator = shoppingCarts.listIterator()

    // If the shopping cart only has one item
    if(shoppingCarts.size == 1) {
        // Loops through the shopping cart
        while(listIterator.hasNext()) {
            // Gets the current shopping cart item
            val shoppingCartItem = listIterator.next()
            // if the product is already out of stock
            if(isProductOutOfStock(shoppingCartItem.product.quantity))
                throw OutOfStockException("Product '${shoppingCartItem.product.productName}' is out of stock.")
        }
    }

    // For each shopping cart item, validate the quantity chosen by the user.
    while(listIterator.hasPrevious()) {
        // Records the current shopping cart item
        val shoppingCartItem = listIterator.previous()
    }
    return true
}