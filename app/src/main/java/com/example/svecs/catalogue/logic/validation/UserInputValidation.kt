package com.example.svecs.catalogue.logic.validation

import com.example.svecs.catalogue.logic.exception.BeyondProductQuantityException
import com.example.svecs.catalogue.logic.exception.InvalidUserInputException
import com.example.svecs.catalogue.logic.exception.NoUserInputException

fun isInputQuantityValid(input : String, productQuantity : Int, editCart : Boolean = false) : Boolean {
    // Checks whether the input quantity is null/empty
    // Null value check
    if(input.isBlank())
        throw NoUserInputException("Quantity cannot be blank.")
    // Checks whether the input quantity is invalid
    // Data type check
    else if(input.toIntOrNull() == null)
        throw InvalidUserInputException("Quantity should consist of digits only.")
    /*// if the quantity is a double
    else if(input.contains(Regex("\\d+\\.\\d+")))
        throw InvalidUserInputException("Quantity should be a whole number.")*/
    // Checks whether the input quantity is negative
    // Allow the user to remove the item if the user is actually editing the cart
    else if(input.toInt() == 0 && !editCart)
        throw InvalidUserInputException("Quantity cannot be zero (0).")
    else if(input.toInt() < 0)
        throw InvalidUserInputException("Quantity cannot be negative.")
    // Limit check
    else if(input.toInt() > productQuantity)
        throw BeyondProductQuantityException(
            "Quantity should not go beyond the available stock quantity ($productQuantity)."
        )
    return true
}