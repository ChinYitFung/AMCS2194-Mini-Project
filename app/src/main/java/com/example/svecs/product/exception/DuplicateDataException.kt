package com.example.svecs.product.exception

class DuplicateDataException(
    override val message: String?    // Overrides the message of the original exception
) : Exception() {
    // Nothing
}