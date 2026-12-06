package com.example.svecs.catalogue.logic.exception

class InvalidUserInputException(
    override val message: String? = "This input should consist of digits only."
) : Exception() {
}