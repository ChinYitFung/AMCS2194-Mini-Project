package com.example.svecs.shoppingcart.exception

class OutOfStockException(
    override val message: String? = "This item is out of stock."
) : Exception() {
}