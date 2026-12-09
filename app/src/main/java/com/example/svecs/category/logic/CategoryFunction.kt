package com.example.svecs.category.logic

import com.example.svecs.category.exception.DuplicateDataException
import com.example.svecs.category.model.Category
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun fetchCategories(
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

suspend fun fetchCategory(
    supabaseUrl : String,
    supabaseKey : String,
    categoryId : Int
) : Category? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    // Declares and initialises variable(s)
    var category : Category? = null
    var result : List<Category>? = null

    // Retrieves a list of promotions from the cloud database as a background thread
    withContext(Dispatchers.IO) {
        // Add try...catch block to avoid crashes
        try {
            result = supabase.from("Category")
                .select(
                    columns = Columns.ALL
                ) {
                    filter {
                        eq("categoryId", categoryId)
                    }
                }.decodeList<Category>()
        } catch (e: Exception) {
            throw e
        }
    }

    result?.size?.let {
        // Checks whether the 'product' variable has more than one product
        if(it == 1)
            category = result.get(0)
        else
            throw DuplicateDataException(
                message = "The categoryId ($categoryId) is associated with more than one category, but it should be impossible.\n\nPlease contact the developers for more details."
            )
    }

    // Returns the list of categories to the calling function
    return category
}

suspend fun fetchCategoriesWithImage(
    supabaseUrl: String,
    supabaseKey: String
) : List<CategoryImage>? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    // Declares and initialises variable(s)
    var categories : List<CategoryImage>? = null

    // Retrieves a list of promotions from the cloud database as a background thread
    withContext(Dispatchers.IO) {
        // Add try...catch block to avoid crashes
        try {
            categories = supabase.from("Category")
                .select(columns = Columns.raw(
                    """
                            categoryId,
                            categoryName,
                            Product(
                                productId,
                                categoryId,
                                ProductImage(
                                    productId,
                                    imageBytes
                                )
                             )
                        """.trimIndent()
                ))
                .decodeList<CategoryImage>()
        } catch (e: Exception) {
            throw e
        }
    }

    // Returns the list of categories to the calling function
    return categories
}

@kotlinx.serialization.Serializable
private data class FormCategory(
    val categoryName: String
)

suspend fun addCategory(
    supabaseUrl: String,
    supabaseKey: String,
    categoryName: String
): Boolean {
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    return withContext(Dispatchers.IO) {
        try {
            val payload = FormCategory(categoryName = categoryName)
            supabase.from("Category").insert(payload)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}

suspend fun editCategory(
    supabaseUrl: String,
    supabaseKey: String,
    categoryId: Int,
    categoryName: String
): Boolean {
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    return withContext(Dispatchers.IO) {
        try {
            val updateMap = mapOf("categoryName" to categoryName)
            supabase.from("Category").update(updateMap) {
                filter {
                    eq("categoryId", categoryId)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}

suspend fun deleteCategory(
    supabaseUrl: String,
    supabaseKey: String,
    categoryId: Int
): Boolean {
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    return withContext(Dispatchers.IO) {
        try {
            supabase.from("Category").delete {
                filter {
                    eq("categoryId", categoryId)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}