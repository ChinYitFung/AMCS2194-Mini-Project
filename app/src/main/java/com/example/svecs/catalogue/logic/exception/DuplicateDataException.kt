package com.example.svecs.catalogue.logic.exception

class DuplicateDataException(
    override val message: String?    // Overrides the message of the original exception
) : Exception() {
    // Nothing
}