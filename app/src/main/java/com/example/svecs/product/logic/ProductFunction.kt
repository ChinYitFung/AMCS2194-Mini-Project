package com.example.svecs.product.logic

import com.example.svecs.product.exception.DuplicateDataException
import com.example.svecs.product.model.Product
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Note: 'suspend' cannot be defined as a composable function!
suspend fun fetchProduct(
    supabaseUrl : String,
    supabaseKey : String,
    productId : Int
) : Product? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    // Declares and initialises variable(s)
    var product : Product? = null
    var result : List<Product>? = null

    // Retrieves a list of promotions from the cloud database as a background thread
    withContext(Dispatchers.IO) {
        // Add try...catch block to avoid crashes
        try {
            result = supabase.from("Product")
                .select(
                    columns = Columns.ALL
                    /*Columns.raw(
                        """
                            productId,
                            productName,
                            productDescription,
                            Category(
                                categoryId,
                                categoryName
                            ),
                            quantity,
                            price,
                            ProductImage(
                                imageBytes
                            ),
                            Promotion (
                                discountPercentage,
                                startDate,
                                endDate
                            )
                    """.trimIndent()
                    )*/
                ) {
                    filter {
                        eq("productId", productId)
                    }
                }.decodeList<Product>()
        } catch (e: Exception) {
            throw e
        }
    }

    result?.size?.let {
        // Checks whether the 'product' variable has more than one product
        if(it == 1)
            product = result.get(0)
        else
            throw DuplicateDataException(
                message = "The productId ($productId) is associated with more than one product, but it should be impossible.\n\nPlease contact the developers for more details."
            )
    }

    // Returns the list of categories to the calling function
    return product
}

suspend fun fetchProductsByCategoryId(
    supabaseUrl: String,
    supabaseKey: String,
    categoryId: Int
) : List<Product>? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl, // R.string.supabase_db_name
        supabaseKey = supabaseKey  // R.string.supabase_db_key
    ) {
        install(Postgrest)
    }

    // Search results
    // If searchResults == null, then the search results are not fetched yet.
    var searchResults : List<Product>? = null

    // Retrieves a list of promotions from the cloud database as a background thread
    withContext(Dispatchers.IO) {
        // Add try...catch block to avoid crashes
        try {
            // Initlalises a variable for the list of promotions
            //var promotions : List<Promotion>

            // if the customer is looking for promotions
            // if a category has been selected
            searchResults = supabase.from("Product")
                .select(
                    columns = Columns.ALL
                    /*Columns.raw(
                            """
                                productId,
                                productName,
                                Category(
                                    categoryId,
                                    categoryName
                                ),
                                quantity,
                                price,
                                ProductImage(
                                    imageBytes
                                ),
                                Promotion (
                                    discountPercentage,
                                    startDate,
                                    endDate
                                )
                        """.trimIndent()*/
                ) {
                    filter {
                        eq("categoryId", categoryId)
                    }
                }.decodeList<Product>()
        } catch (e: Exception) {
            throw e
        }
    }

    // Returns the search function to the calling function
    return searchResults
}

fun isProductLowInStock(quantity : Int) : Boolean {
    return quantity < 10
}

fun isProductOutOfStock(quantity: Int) : Boolean {
    return quantity == 0
}