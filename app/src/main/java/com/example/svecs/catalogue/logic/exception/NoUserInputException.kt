package com.example.svecs.catalogue.logic.exception

class NoUserInputException(
    override val message: String? = "This input cannot be blank."
) : Exception() {
}