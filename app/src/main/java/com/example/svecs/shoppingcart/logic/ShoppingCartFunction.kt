package com.example.svecs.shoppingcart.logic

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun getShoppingCarts(
    supabaseUrl : String,
    supabaseKey : String,
    //productId : Int,
    customerId: Int,
) : List<ShoppingCartItem>? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    // Declares and initialises variable(s)
    var shoppingCarts : List<ShoppingCartItem>? = null

    // Retrieves a list of promotions from the cloud database as a background thread
    withContext(Dispatchers.IO) {
        // Add try...catch block to avoid crashes
        try {
            shoppingCarts = supabase.from("ShoppingCart")
                .select(columns = Columns.raw(
                    """
                            productId,
                            quantity,
                            Product(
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
                            ),
                            Customer(
                                customerId
                            )
                """.trimIndent()
                )) {
                    filter {
                        //eq("productId", productId)
                        eq("customerId", customerId)
                    }
                }
                .decodeList<ShoppingCartItem>()
        } catch (e: Exception) {
            throw e
        }
    }

    // Returns the list of categories to the calling function
    return shoppingCarts
}