package com.example.svecs.catalogue.logic.search

import com.example.svecs.catalogue.logic.search.promotion.Promotion
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun searchProducts(
    supabaseUrl: String,
    supabaseKey: String,
    searchCriteriaState: String? = null,
    categoryIdState: Int? = null,
    findPromotionState: Boolean = false
) : List<com.example.svecs.catalogue.logic.search.product.Product>? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl, // R.string.supabase_db_name
        supabaseKey = supabaseKey  // R.string.supabase_db_key
    ) {
        install(Postgrest)
    }

    // Initialises a mutable list
    // Note: 'listOf' is read-only, so 'mutableListOf' must be used.
    val conversionList = mutableListOf<com.example.svecs.catalogue.logic.search.product.Product>()

    // Search results
    // If searchResults == null, then the search results are not fetched yet.
    var searchResults : List<com.example.svecs.catalogue.logic.search.product.Product>? = null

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
                            productName,
                            Category(
                                categoryId,
                                categoryName
                            ),
                            quantity,
                            price,
                            ProductImage(
                                imageBytes
                            )
                        )
                    """.trimIndent()
                        )
                    ).decodeList<Promotion>()
                // Parses each promotion into products
                promotions.forEach { promotion ->
                    conversionList.add(
                        com.example.svecs.catalogue.logic.search.product.Product(
                            productId = promotion.productId,
                            productName = promotion.product.productName,
                            quantity = promotion.product.quantity,
                            price = promotion.product.price,
                            category = promotion.product.category,
                            promotion = com.example.svecs.catalogue.logic.Promotion(
                                discountPercentage = promotion.discountPercentage,
                                startDate = promotion.startDate,
                                endDate = promotion.endDate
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
                            eq("categoryId", categoryIdState)
                        }
                    }.decodeList<com.example.svecs.catalogue.logic.search.product.Product>()
            } else if(searchCriteriaState != null) {
                searchResults = supabase.from("Product")
                    .select(
                        columns = Columns.raw(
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
                    """.trimIndent()
                        )
                    ) {
                        filter {
                            ilike("productName", "%$searchCriteriaState%")
                        }
                    }.decodeList<com.example.svecs.catalogue.logic.search.product.Product>()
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