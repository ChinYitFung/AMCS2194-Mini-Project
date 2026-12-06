package com.example.svecs.productimage.exception

class DuplicateDataException(
    override val message: String?    // Overrides the message of the original exception
) : Exception() {
    // Nothing
}