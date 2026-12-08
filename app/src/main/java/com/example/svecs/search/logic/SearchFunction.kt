package com.example.svecs.search.logic

import com.example.svecs.promotion.model.Promotion
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// does not work
suspend fun searchProducts(
    supabaseUrl: String,
    supabaseKey: String,
    searchCriteriaState: String? = null,
    categoryIdState: Int? = null,
    findPromotionState: Boolean = false,
    numRows : Long? = null
) : List<SearchResult>? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl, // R.string.supabase_db_name
        supabaseKey = supabaseKey  // R.string.supabase_db_key
    ) {
        install(Postgrest)
    }

    // Initialises a mutable list
    // Note: 'listOf' is read-only, so 'mutableListOf' must be used.
    val conversionList = mutableListOf<SearchResult>()

    // Search results
    // If searchResults == null, then the search results are not fetched yet.
    var searchResults : List<SearchResult>? = null

    // Retrieves a list of promotions from the cloud database as a background thread
    withContext(Dispatchers.IO) {
        // Add try...catch block to avoid crashes
        try {
            // Initlalises a variable for the list of promotions
            //var promotions : List<Promotion>

            // if the customer is looking for promotions
            if(findPromotionState){
                // Clears the conversion list
                conversionList.clear()
                // Initialises a variable that stores a list of promotions
                // Retrieves the list of promotions from the cloud database
                val promotions = supabase.from("Promotion")
                    .select(
                        columns = Columns.raw(
                            """
                        productId,
                        discountPercentage,
                        startDate,
                        endDate,
                        Product (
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
                                productId,
                                imageBytes
                            )
                        )
                    """.trimIndent()
                        )
                    ) {
                        if(numRows != null)
                            limit(count = numRows)
                    }
                    .decodeList<PromotionResult>()
                // Parses each promotion into products
                promotions.forEach { promotion ->
                    conversionList.add(
                        SearchResult(
                            productId = promotion.productId,
                            productName = promotion.product.productName,
                            productDescription = promotion.product.productDescription,
                            quantity = promotion.product.quantity,
                            price = promotion.product.price,
                            category = promotion.product.category,
                            promotion = Promotion(
                                productId = promotion.productId,
                                discountPercentage = promotion.discountPercentage,
                                startDate = promotion.startDate,
                                endDate = promotion.endDate,
                            ),
                            productImage = promotion.product.productImage
                        )
                    )
                }
                // Assigns the conversion list to search results
                searchResults = conversionList
            }
            // if a category has been selected
            else if(categoryIdState != null) {
                searchResults = supabase.from("Product")
                    .select(
                        columns = Columns.raw(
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
                                productId,
                                imageBytes
                            ),
                            Promotion (
                                productId,
                                discountPercentage,
                                startDate,
                                endDate
                            )
                    """.trimIndent()
                        )
                    ) {
                        filter {
                            eq("categoryId", categoryIdState)
                        }
                    }.decodeList<SearchResult>()
            } else if(searchCriteriaState != null) {
                searchResults = supabase.from("Product")
                    .select(
                        columns = Columns.raw(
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
                        )
                    ) {
                        filter {
                            ilike("productName", "%$searchCriteriaState%")
                        }
                    }.decodeList<SearchResult>()
            } else {
                // Does nothing
            }
        } catch (e: Exception) {
            throw e
        }
    }

    // Returns the search function to the calling function
    return searchResults
}