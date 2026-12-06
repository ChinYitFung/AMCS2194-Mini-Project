package com.example.svecs.error.enumerator

enum class ErrorType(
    val errorMsg : String,
    val solution : String,
    val fatal : Boolean,
    val canRetry : Boolean
) {
    GENERIC(
        "An error occurred.",
        "Wait a bit and try again.",
        false,
        true
    ),
    SUPABASE_ERROR(
        "Error with database",
        "Please wait a bit, then try again.",
        false,
        true),
    UI_THREAD_ERROR(
        "Error with graphical user interface",
        "You should report it to our software engineers.",
        true,
        false),
    DB_PRIMARY_KEY_NOT_UNIQUE(
        "Error with database's records",
        "It shouldn't happen. Please report it to the software engineers.",
        true,
        false),
    WRITING_BYTES_TO_CACHE_ERROR(
        "Error with caching the image",
        "Please try again with the same or another file.",
        false,
        false),
    APP_NAVIGATION_ERROR(
        "Error with app navigation",
        "The screen might be unavailable or have encountered an error.",
        false,
        false
    )
}