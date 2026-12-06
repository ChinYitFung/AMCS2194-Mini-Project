package com.example.svecs.product.logic

import com.example.svecs.catalogue.logic.exception.DuplicateDataException
import com.example.svecs.catalogue.logic.product.Product
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Note: 'suspend' cannot be defined as a composable function!
suspend fun getProduct(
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