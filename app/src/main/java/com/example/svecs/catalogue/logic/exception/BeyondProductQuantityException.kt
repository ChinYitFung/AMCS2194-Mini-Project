package com.example.svecs.catalogue.logic.exception

class BeyondProductQuantityException(
    override val message: String? = "Quantity should not go beyond the product's stock quantity."
) : Exception() {
}