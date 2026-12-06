package com.example.svecs.productimage.logic

import android.util.Log
import com.example.svecs.productimage.exception.DuplicateDataException
import com.example.svecs.productimage.model.ProductImage
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun fetchProductImage(
    supabaseUrl : String,
    supabaseKey : String,
    productId : Int
) : ProductImage? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    // Declares and initialises variable(s)
    var productImage : ProductImage? = null
    var result : List<ProductImage>? = null

    // Retrieves a list of promotions from the cloud database as a background thread
    withContext(Dispatchers.IO) {
        // Add try...catch block to avoid crashes
        try {
            result = supabase.from("ProductImage")
                .select(
                    columns = Columns.ALL
                ) {
                    filter {
                        eq("productId", productId)
                    }
                }.decodeList<ProductImage>()
        } catch (e: Exception) {
            throw e
        }
    }

    result?.size?.let {
        // Checks whether the 'product' variable has more than one product
        if(it == 0)
            Log.e("fetchProductImage", "No product image for productId ($productId")
        else if(it == 1)
            productImage = result[0]
        else
            throw DuplicateDataException(
                message = "The productId ($productId) is associated with more than one product image, but it should be impossible.\n\nPlease contact the developers for more details."
            )
    }

    // Returns the list of categories to the calling function
    return productImage
}