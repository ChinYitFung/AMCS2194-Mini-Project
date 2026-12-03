package com.example.svecs.catalogue.logic

import com.example.svecs.catalogue.model.Category
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun getCategories(
    supabaseUrl: String,
    supabaseKey: String
) : List<Category>? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    // Declares and initialises variable(s)
    var categories : List<Category>? = null

    // Retrieves a list of promotions from the cloud database as a background thread
    withContext(Dispatchers.IO) {
        // Add try...catch block to avoid crashes
        try {
            categories = supabase.from("Category")
                .select(columns = Columns.ALL)
                .decodeList<Category>()
        } catch (e: Exception) {
            throw e
        }
    }

    // Returns the list of categories to the calling function
    return categories
}