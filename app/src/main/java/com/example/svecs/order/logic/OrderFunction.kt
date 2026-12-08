package com.example.svecs.order.logic

import com.example.svecs.order.exception.DuplicateDataException
import com.example.svecs.order.model.Order
import com.example.svecs.product.logic.isProductOutOfStock
import com.example.svecs.promotion.model.Promotion
import com.example.svecs.search.card.customer.isPromotionAvailable
import com.example.svecs.shoppingcart.logic.ShoppingCartItem
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.toJavaLocalDate
import java.time.LocalDate
import java.util.Locale

suspend fun fetchOrders(
    supabaseUrl : String,
    supabaseKey : String
) : List<Order>? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    // Declares and initialises variable(s)
    var orders : List<Order>? = null

    // Retrieves a list of orders from the cloud database as a background thread
    withContext(Dispatchers.IO) {
        // Add try...catch block to avoid crashes
        try {
            orders = supabase.from("Order")
                .select(columns = Columns.ALL)
                .decodeList<Order>()
        } catch (e: Exception) {
            throw e
        }
    }

    // Returns the list of orders to the calling function
    return orders
}

suspend fun fetchOrdersByCustomerId(
    supabaseUrl : String,
    supabaseKey : String,
    customerId: Int,
) : List<Order>? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    // Declares and initialises variable(s)
    var orders : List<Order>? = null

    // Retrieves a list of orders from the cloud database as a background thread
    withContext(Dispatchers.IO) {
        // Add try...catch block to avoid crashes
        try {
            orders = supabase.from("Order")
                .select(columns = Columns.ALL) {
                    filter {
                        eq("customerId", customerId)
                    }
                }
                .decodeList<Order>()
        } catch (e: Exception) {
            throw e
        }
    }

    // Returns the list of orders to the calling function
    return orders
}

suspend fun fetchOrderByOrderId(
    supabaseUrl : String,
    supabaseKey : String,
    orderId: Int,
) : Order? {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    // Declares and initialises variable(s)
    var result : List<Order>? = null
    var order : Order? = null

    // Retrieves a list of orders from the cloud database as a background thread
    withContext(Dispatchers.IO) {
        // Add try...catch block to avoid crashes
        try {
            result = supabase.from("Order")
                .select(columns = Columns.ALL) {
                    filter {
                        eq("orderId", orderId)
                    }
                }
                .decodeList<Order>()
        } catch (e: Exception) {
            throw e
        }
    }

    result?.size?.let {
        // Checks whether the 'product' variable has more than one product
        if(it == 1)
            order = result.get(0)
        else
            throw DuplicateDataException(
                message = "The orderId ($orderId) is associated with more than one order, but it should be impossible.\n\nPlease contact the developers for more details."
            )
    }

    // Returns the order to the calling function
    return order
}

suspend fun editOrderStatusById(
    supabaseUrl : String,
    supabaseKey : String,
    orderId: Int,
    orderStatus : String
) : Boolean {
    // Initialises the 'Supabase' client with the 'supabaseUrl' and 'supabaseKey' from 'tokens.xml'
    val supabase = createSupabaseClient(
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    ) {
        install(Postgrest)
    }

    try {
        // Add a product to the shopping cart
        withContext(Dispatchers.IO) {
            supabase.from("Order").update(
                {
                    set("orderStatus", orderStatus)
                }
            ) {
                filter {
                    eq("orderId", orderId)
                }
            }
        }
    } catch(e : Exception) {
        throw e
    }

    // To indicate that the status of the order has been edited successfully
    return true
}

fun calculateTotalPrice(price : Double, quantity : Int,
                        promotion: Promotion?) : Double {
    val price = if(promotion != null && isPromotionAvailable(LocalDate.now(), promotion.startDate.toJavaLocalDate(), promotion.endDate.toJavaLocalDate()))
        calculateDiscountedPrice(price, promotion.discountPercentage) else price
    return quantity * price;
}

fun calculateSubtotal(shoppingCarts: List<ShoppingCartItem>) : Double {
    // Initialises necessary variables
    var subtotal : Double = 0.0

    // Retrieves the iterator for shoppingCarts
    val listIterator = shoppingCarts.listIterator()

    // For each shopping cart item, validate the quantity chosen by the user.
    while(listIterator.hasNext()) {
        // Records the current shopping cart item
        val shoppingCartItem = listIterator.next()
        // Skips if the current shopping cart item is out of stock
        if(!isProductOutOfStock(shoppingCartItem.product.quantity))
            subtotal += calculateTotalPrice(shoppingCartItem.product.price, shoppingCartItem.quantity, shoppingCartItem.product.promotion)
    }

    return subtotal
}

fun calculateSalesServiceTax(subtotal : Double) : Double {
    return subtotal * 0.06
}

fun calculateGrandTotal(subtotal : Double, sst : Double, rounding : Boolean = true) : Double {
    val grandTotal = subtotal + sst
    return if(rounding) roundDoubleToTwoDecimalPlaces(grandTotal) else grandTotal
}

fun roundDoubleToTwoDecimalPlaces(price: Double) : Double {
    return String.format(locale = Locale.ENGLISH, "%.2f", price).toDouble()
}

fun displayPrice(price : Double, currency : String = "RM") : String {
    // Note: Use locale to replace the original 'format' function that causes bugs.
    return String.format(locale = Locale.ENGLISH, "$currency%.2f", price)/*currency + BigDecimal(price)
        .setScale(2, RoundingMode.CEILING)
        .toString()*/
}

fun calculateDiscountedPrice(price : Double, discountPercentage: Double) : Double {
    return price * (1 - discountPercentage)
}

fun displayTelephoneNum(telephoneNum : String) : String {
    return "+$telephoneNum"
}