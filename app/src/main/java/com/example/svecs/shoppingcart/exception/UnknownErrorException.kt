package com.example.svecs.shoppingcart.exception

class UnknownErrorException(
    override val message: String? = "Something unknown just happened. Please try again."
) : Exception() {
}