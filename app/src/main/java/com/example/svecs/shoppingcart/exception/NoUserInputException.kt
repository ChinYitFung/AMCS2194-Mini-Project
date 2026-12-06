package com.example.svecs.shoppingcart.exception

class NoUserInputException(
    override val message: String? = "This input cannot be blank."
) : Exception() {
}