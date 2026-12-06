package com.example.svecs.category.exception

class DuplicateDataException(
    override val message: String?    // Overrides the message of the original exception
) : Exception() {
    // Nothing
}