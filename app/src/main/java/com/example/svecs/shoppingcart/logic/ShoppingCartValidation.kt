package com.example.svecs.shoppingcart.logic

import com.example.svecs.product.logic.fetchProduct
import com.example.svecs.product.model.Product
import com.example.svecs.shoppingcart.exception.BeyondProductQuantityException
import com.example.svecs.shoppingcart.exception.InvalidUserInputException
import com.example.svecs.shoppingcart.exception.ItemNotFoundException
import com.example.svecs.shoppingcart.exception.OutOfStockException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Should validate the quantity before adding to cart
suspend fun validateCartQuantity(
    supabaseUrl: String,
    supabaseKey: String,
    cartQuantity: Int,
    productId: Int,
) : Boolean {
    // initialises necessary variables
    var product : Product? = null

    // gets the latest product's quantity
    withContext(Dispatchers.Main) {
        try {
            product = fetchProduct(
                supabaseUrl = supabaseUrl,
                supabaseKey = supabaseKey,
                productId = productId
            )
            if(product == null)
                throw ItemNotFoundException("The product $productId does not exist.")
            else
                isCartQuantityValid(product = product, cartQuantity = cartQuantity)
        } catch(e : Exception) {
            throw e
        }
    }

    return true
}

fun isCartQuantityValid(product: Product, cartQuantity: Int) : Boolean {
    if (cartQuantity == 0)
        throw InvalidUserInputException("Quantity cannot be zero (0).")
    else if (cartQuantity < 0)
        throw InvalidUserInputException("Quantity cannot be negative.")
    else if(product.quantity == 0)
        throw OutOfStockException("This product is out of stock now.")
    else if (cartQuantity > product.quantity)
        throw BeyondProductQuantityException(
            "Quantity should not go beyond the available stock quantity (${product.quantity})."
        )
    return true
}