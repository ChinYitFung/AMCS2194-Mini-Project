package com.example.svecs.shoppingcart.logic

import android.util.Log
import com.example.svecs.shoppingcart.exception.DuplicateDataException
import com.example.svecs.shoppingcart.exception.UnknownErrorException
import com.example.svecs.shoppingcart.model.ShoppingCart
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun fetchShoppingCarts(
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
                                    productId,
                                    imageBytes
                                ),
                                Promotion (
                                    productId,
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

suspend fun deleteShoppingCart(
    supabaseUrl : String,
    supabaseKey : String,
    productId : Int,
    customerId : Int,
) : Boolean {
    // Initialises variables
    var success = false

    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    // Deletes the shopping cart item
    withContext(Dispatchers.IO) {
        try {
            supabase.from("ShoppingCart").delete {
                filter {
                    eq("productId", productId)
                    eq("customerId", customerId)
                }
            }
            success = true
        } catch(e : Exception) {
            throw e
        }
    }

    // To indicate that the data has been deleted successfully
    return success
}

suspend fun addShoppingCart(
    supabaseUrl : String,
    supabaseKey : String,
    shoppingCart: ShoppingCart
) : Boolean {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }
    var success = false

    // Add a product to the shopping cart
    try {
        // Validates the quantity requested by the user
        if(validateCartQuantity(
                supabaseUrl = supabaseUrl,
                supabaseKey = supabaseKey,
                cartQuantity = shoppingCart.quantity,
                productId = shoppingCart.productId
        )) {
            withContext(Dispatchers.IO) {
                supabase.from("ShoppingCart").insert(
                    shoppingCart
                )
                success = true
            }
        } else {
            throw UnknownErrorException()
        }
    } catch (e : PostgrestRestException) {
        e.printStackTrace() // for Android Studio
        /*
        * io.github.jan.supabase.postgrest.exception.PostgrestRestException:
        * duplicate key value violates unique constraint "ShoppingCart_pkey"
        * */
        throw DuplicateDataException("This product is already in your cart.")
    } catch(e: Exception) {
        // for debugging
        // android studio
        e.printStackTrace()
        Log.e("addShoppingCart", e.stackTraceToString())
        throw e
    }

    // To indicate that the data has been deleted successfully
    return success
}

suspend fun editShoppingCart(
    supabaseUrl : String,
    supabaseKey : String,
    productId : Int,
    customerId : Int,
    quantity : Int
) : Boolean {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    try {
        // Validates the quantity requested by the user
        if(validateCartQuantity(
                supabaseUrl = supabaseUrl,
                supabaseKey = supabaseKey,
                cartQuantity = quantity,
                productId = productId
            )) {
            // Add a product to the shopping cart
            withContext(Dispatchers.IO) {
                supabase.from("ShoppingCart").update(
                    {
                        set("quantity", quantity)
                    }
                ) {
                    filter {
                        eq("productId", productId)
                        eq("customerId", customerId)
                    }
                }
            }
        }
    } catch(e : Exception) {
        throw e
    }

    // To indicate that the data has been deleted successfully
    return true
}

suspend fun fetchShoppingCart(
    supabaseUrl : String,
    supabaseKey : String,
    productId : Int,
    customerId: Int,
) : ShoppingCart? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    // Declares and initialises variable(s)
    var result : List<ShoppingCart>? = null
    var shoppingCart : ShoppingCart? = null

    // Retrieves a list of promotions from the cloud database as a background thread
    withContext(Dispatchers.IO) {
        // Add try...catch block to avoid crashes
        try {
            result = supabase.from("ShoppingCart")
                .select(columns = Columns.ALL) {
                    filter {
                        eq("productId", productId)
                        eq("customerId", customerId)
                    }
                }
                .decodeList<ShoppingCart>()
        } catch (e: Exception) {
            throw e
        }
    }

    result?.size?.let {
        // Checks whether the 'product' variable has more than one product
        if(it == 0) // Does nothing
            Log.e("fetchShoppingCart", "The product $productId is not added into the cart.")
        else if(it == 1)
            shoppingCart = result[0]
        else
            throw DuplicateDataException(
                message = "The productId ($productId) is associated with more than one shopping cart, but it should be impossible.\n\nPlease contact the developers for more details."
            )
    }

    // Returns the shopping cart to the calling function
    return shoppingCart
}

suspend fun fetchDeliveryDetailByCustomerId(
    supabaseUrl : String,
    supabaseKey : String,
    customerId : Int
) : DeliveryDetail? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    // Declares and initialises variable(s)
    var deliveryDetail : DeliveryDetail? = null
    var result : List<DeliveryDetail>? = null

    // Retrieves a list of promotions from the cloud database as a background thread
    withContext(Dispatchers.IO) {
        // Add try...catch block to avoid crashes
        try {
            result = supabase.from("Customer")
                .select(
                    columns = Columns.raw(
                        """
                            customerId,
                            customerName,
                            customerAddress,
                            telephoneNumber,
                            emailAddress
                    """.trimIndent()
                    )
                ) {
                    filter {
                        eq("customerId", customerId)
                    }
                }.decodeList<DeliveryDetail>()
        } catch (e: Exception) {
            throw e
        }
    }

    result?.size?.let {
        // Checks whether the 'product' variable has more than one product
        if(it == 1)
            deliveryDetail = result.get(0)
        else
            throw DuplicateDataException(
                message = "The customerId ($customerId) is associated with more than one customer, but it should be impossible.\n\nPlease contact the developers for more details."
            )
    }

    // Returns the customer's details to the calling function
    return deliveryDetail
}