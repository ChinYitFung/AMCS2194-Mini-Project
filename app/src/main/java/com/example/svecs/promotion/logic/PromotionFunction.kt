package com.example.svecs.promotion.logic

import android.util.Log
import com.example.svecs.promotion.exception.DuplicateDataException
import com.example.svecs.promotion.model.Promotion
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun fetchPromotion(
    supabaseUrl : String,
    supabaseKey : String,
    productId : Int
) : Promotion? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    // Declares and initialises variable(s)
    var promotion : Promotion? = null
    var result : List<Promotion>? = null

    // Retrieves a list of promotions from the cloud database as a background thread
    withContext(Dispatchers.IO) {
        // Add try...catch block to avoid crashes
        try {
            result = supabase.from("Promotion")
                .select(
                    columns = Columns.ALL
                ) {
                    filter {
                        eq("productId", productId)
                    }
                }.decodeList<Promotion>()
        } catch (e: Exception) {
            throw e
        }
    }

    result?.size?.let {
        // for debugging
        Log.e("fetchPromotion", "Size: $it")

        // Checks whether the 'product' variable has more than one product
        if(it == 0)
            Log.e("fetchPromotion", "No promotion for productId ($productId")
        else if(it == 1)
            promotion = result[0]
        else
            throw DuplicateDataException(
                message = "The productId ($productId) is associated with more than one promotion, but it should be impossible.\n\nPlease contact the developers for more details."
            )
    }

    // Returns the list of categories to the calling function
    return promotion
}

// fetches a list of promotions
suspend fun fetchPromotions(
    supabaseUrl: String,
    supabaseKey: String,
) : List<Promotion>? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl, // R.string.supabase_db_name
        supabaseKey = supabaseKey  // R.string.supabase_db_key
    ) {
        install(Postgrest)
    }

    // Initialises a variable that stores a list of promotions
    // If searchResults == null, then the search results are not fetched yet.
    var promotions : List<Promotion>? = null

    // Retrieves a list of promotions from the cloud database as a background thread
    withContext(Dispatchers.IO) {
        // Add try...catch block to avoid crashes
        try {
            // Initlalises a variable for the list of promotions
            //var promotions : List<Promotion>
            // Retrieves the list of promotions from the cloud database
            promotions = supabase.from("Promotion")
                .select(
                    columns = Columns.ALL
                /*Columns.raw(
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
                    """.trimIndent()*/
                ).decodeList<Promotion>()
        } catch (e: Exception) {
            throw e
        }
    }

    // Returns the promotions to the calling function
    return promotions
}