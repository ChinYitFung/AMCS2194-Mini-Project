package com.example.svecs.shoppingcart.exception

class InvalidUserInputException(
    override val message: String? = "This input should consist of digits only."
) : Exception() {
}