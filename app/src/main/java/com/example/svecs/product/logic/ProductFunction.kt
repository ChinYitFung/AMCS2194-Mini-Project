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

@kotlinx.serialization.Serializable
private data class InsertProductPayload(
    val productName: String,
    val productDescription: String?,
    val quantity: Int,
    val price: Double,
    val categoryId: Int?
)

@kotlinx.serialization.Serializable
private data class InsertProductResponse(
    val productId: Int
)

suspend fun fetchAllProductsWithDetail(
    supabaseUrl: String,
    supabaseKey: String
): List<com.example.svecs.search.logic.SearchResult>? {
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    var result: List<com.example.svecs.search.logic.SearchResult>? = null
    withContext(Dispatchers.IO) {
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
                ).decodeList<com.example.svecs.search.logic.SearchResult>()
        } catch (e: Exception) {
            throw e
        }
    }
    return result
}

suspend fun fetchProductDetailById(
    supabaseUrl: String,
    supabaseKey: String,
    productId: Int
): com.example.svecs.search.logic.SearchResult? {
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    var result: List<com.example.svecs.search.logic.SearchResult>? = null
    withContext(Dispatchers.IO) {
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
                        eq("productId", productId)
                    }
                }.decodeList<com.example.svecs.search.logic.SearchResult>()
        } catch (e: Exception) {
            throw e
        }
    }
    return result?.firstOrNull()
}

suspend fun addProduct(
    supabaseUrl: String,
    supabaseKey: String,
    productName: String,
    productDescription: String?,
    categoryId: Int?,
    quantity: Int,
    price: Double,
    imageBytes: String?,
    discountPercentage: Double?,
    startDate: kotlinx.datetime.LocalDate?,
    endDate: kotlinx.datetime.LocalDate?
): Boolean {
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    return withContext(Dispatchers.IO) {
        try {
            val payload = InsertProductPayload(
                productName = productName,
                productDescription = productDescription,
                quantity = quantity,
                price = price,
                categoryId = categoryId
            )
            val insertedProduct = supabase.from("Product")
                .insert(payload) {
                    select()
                }
                .decodeSingle<InsertProductResponse>()

            val newProductId = insertedProduct.productId

            // Handle ProductImage
            if (!imageBytes.isNullOrBlank()) {
                val imagePayload = mapOf(
                    "productId" to newProductId,
                    "imageBytes" to imageBytes
                )
                supabase.from("ProductImage").insert(imagePayload)
            }

            // Handle Promotion
            if (discountPercentage != null && discountPercentage > 0 && startDate != null && endDate != null) {
                val promotionPayload = mapOf(
                    "productId" to newProductId,
                    "discountPercentage" to discountPercentage,
                    "startDate" to startDate.toString(),
                    "endDate" to endDate.toString()
                )
                supabase.from("Promotion").insert(promotionPayload)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}

suspend fun editProduct(
    supabaseUrl: String,
    supabaseKey: String,
    productId: Int,
    productName: String,
    productDescription: String?,
    categoryId: Int?,
    quantity: Int,
    price: Double,
    imageBytes: String?,
    discountPercentage: Double?,
    startDate: kotlinx.datetime.LocalDate?,
    endDate: kotlinx.datetime.LocalDate?
): Boolean {
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    return withContext(Dispatchers.IO) {
        try {
            // Update product fields
            val productUpdateMap = mapOf(
                "productName" to productName,
                "productDescription" to productDescription,
                "quantity" to quantity,
                "price" to price,
                "categoryId" to categoryId
            )
            supabase.from("Product").update(productUpdateMap) {
                filter {
                    eq("productId", productId)
                }
            }

            // Update ProductImage (Delete old & insert new if provided)
            supabase.from("ProductImage").delete {
                filter {
                    eq("productId", productId)
                }
            }
            if (!imageBytes.isNullOrBlank()) {
                val imagePayload = mapOf(
                    "productId" to productId,
                    "imageBytes" to imageBytes
                )
                supabase.from("ProductImage").insert(imagePayload)
            }

            // Update Promotion (Delete old & insert new if provided)
            supabase.from("Promotion").delete {
                filter {
                    eq("productId", productId)
                }
            }
            if (discountPercentage != null && discountPercentage > 0 && startDate != null && endDate != null) {
                val promotionPayload = mapOf(
                    "productId" to productId,
                    "discountPercentage" to discountPercentage,
                    "startDate" to startDate.toString(),
                    "endDate" to endDate.toString()
                )
                supabase.from("Promotion").insert(promotionPayload)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}

suspend fun deleteProduct(
    supabaseUrl: String,
    supabaseKey: String,
    productId: Int
): Boolean {
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    return withContext(Dispatchers.IO) {
        try {
            // Delete related promotion first
            supabase.from("Promotion").delete {
                filter {
                    eq("productId", productId)
                }
            }
            // Delete related product image
            supabase.from("ProductImage").delete {
                filter {
                    eq("productId", productId)
                }
            }
            // Delete product
            supabase.from("Product").delete {
                filter {
                    eq("productId", productId)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}