package com.example.svecs.shoppingcart.exception

class ItemNotFoundException(
    override val message: String? = "The item does not exist."
) : Exception() {
}