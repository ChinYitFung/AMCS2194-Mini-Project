package com.example.svecs.order.exception

class OutOfStockException(
    override val message: String? = "This item is out of stock."
) : Exception() {
}