package com.example.svecs.shoppingcart.exception

class BeyondProductQuantityException(
    override val message: String? = "Quantity should not go beyond the product's stock quantity."
) : Exception() {
}