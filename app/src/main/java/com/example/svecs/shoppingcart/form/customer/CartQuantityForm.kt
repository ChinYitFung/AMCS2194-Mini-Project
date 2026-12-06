package com.example.svecs.shoppingcart.form.customer

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavHostController
import com.example.svecs.R
import com.example.svecs.screen.common.MiniLoadingScreen
import com.example.svecs.shoppingcart.logic.addShoppingCart
import com.example.svecs.shoppingcart.logic.deleteShoppingCart
import com.example.svecs.shoppingcart.logic.editShoppingCart
import com.example.svecs.shoppingcart.logic.isInputQuantityValid
import com.example.svecs.shoppingcart.model.ShoppingCart
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartQuantityForm(
    navController: NavHostController,
    productQuantity: Int,
    cartQuantity: Int? = null,  // if the product has been added to cart
    productId : Int,
    customerId : Int,
    buy: Boolean = false,
    onDismissSuccess: () -> Unit,
    onDismissRequest: () -> Unit,
    show : Boolean = LocalInspectionMode.current
) {
    // For Supabase
    val supabaseUrl = stringResource(R.string.supabase_db_name)
    val supabaseKey = stringResource(R.string.supabase_db_key)

    // Get context
    val context = LocalContext.current

    // Coroutine scope
    val scope = rememberCoroutineScope()

    // Declares and initialises necessary variables
    var selectedQuantity by remember { mutableIntStateOf(cartQuantity ?: 0) }
    // Don't leave 'selectedQuantityState' blank, otherwise the GUI will crash.
    // Note: Making a variable editable must be a mutable UI state.
    var selectedQuantityState by remember { if(cartQuantity == null) mutableStateOf("") else mutableStateOf(selectedQuantity.toString()) }
    // Use 'Exception' objects to detect errors
    var exceptionUserInput : Exception? = remember {null}
    var onRetry : () -> Unit = remember { {} }
    // isLoading
    var isLoading by remember {mutableStateOf(false)}
    // Common modifier
    val modifier = Modifier
        .padding(16.dp)
    // Defines local functions
    fun refreshSelectedQuantity() {
        try {
            if (isInputQuantityValid(
                    input = selectedQuantityState,
                    productQuantity = productQuantity,
                    editCart = cartQuantity != null
            )) {
                // Displays the decremented quantity on the text box
                selectedQuantity = selectedQuantityState.toInt()
                exceptionUserInput = null
            }
        } catch(e : Exception) {
            // Checks whether the user enters a double
            // Note: Don't block the UI states that handle user's input with data validation!
            exceptionUserInput = e
        }
    }

    suspend fun removeCart() {
        isLoading = true
        try {
            val success = deleteShoppingCart(
                supabaseUrl = supabaseUrl,
                supabaseKey = supabaseKey,
                productId = productId,
                customerId = customerId
            )
            // Displays a message if the shopping cart has been deleted
            if (success) {
                Toast
                    .makeText(context, "Product was removed successfully.", Toast.LENGTH_SHORT)
                    .show()
                // Dismiss this cart quantity form
                onDismissSuccess()
            }
        } catch (e: Exception) {
            Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
        }
        isLoading = false
    }

    suspend fun addCart() {
        isLoading = true
        try {
            val success = addShoppingCart(
                    supabaseUrl = supabaseUrl,
                    supabaseKey = supabaseKey,
                    shoppingCart = ShoppingCart(
                        productId = productId,
                        customerId = customerId,
                        quantity = selectedQuantity
                    )
                )
            // Displays a message if the update is a success
            if (success) {
                Toast.makeText(context, "Product was added successfully.", Toast.LENGTH_SHORT).show()
                onDismissSuccess()
                // Goes to the purchase product page whenever successful
                if(buy) {
                    navController.navigate("CheckOutScreen/$customerId")
                }
            }
        } catch(e: Exception) {
            Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
        }
        isLoading = false
    }

    suspend fun editCart() {
        isLoading = true
        try {
            val success = editShoppingCart(
                supabaseUrl = supabaseUrl,
                supabaseKey = supabaseKey,
                productId = productId,
                customerId = customerId,
                quantity = selectedQuantity
            )
            // Displays a message if the update is a success
            if (success) {
                Toast.makeText(context, "The quantity was edited successfully.", Toast.LENGTH_SHORT).show()
                onDismissSuccess()
                if(buy) {
                    navController.navigate("CheckOutScreen/$customerId")
                }
            }
        } catch(e: Exception) {
            Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
        }
        isLoading = false
    }

    fun decrementSelectedQuantity() {
        // Decrements the quality by 1
        selectedQuantity -= 1
        // Updates the text box
        selectedQuantityState = selectedQuantity.toString()
        // Refreshes the selected quantity
        refreshSelectedQuantity()
    }

    fun incrementSelectedQuantity() {
        // Increments the quantity by 1
        selectedQuantity += 1
        // Updates the text box
        selectedQuantityState = selectedQuantity.toString()
        // Refreshes the selected quantity
        refreshSelectedQuantity()
    }

    fun changeSelectedQuantityFromString(newQuantity: String) {
        selectedQuantityState = newQuantity
        refreshSelectedQuantity()
    }

    fun onCancel() {
        onDismissSuccess()
        // Resets the values back to the originals
        selectedQuantity = cartQuantity ?: 0
        selectedQuantityState = if(cartQuantity == null) "" else selectedQuantity.toString()
    }

    // For operations
    fun onRemoveCart() {
        onRetry = {
            scope.launch {
                removeCart()
            }
        }
        onRetry()
    }

    fun onEditCart() {
        onRetry = {
            scope.launch {
                editCart()
            }
        }
        onRetry()
    }

    fun onAddCart() {
        onRetry = {
            scope.launch {
                addCart()
            }
        }
        onRetry()
    }

    if(show) {
        when {
            isLoading ->
                // GUI
                Dialog(
                    onDismissRequest = {
                        onDismissRequest()
                    }
                ) {
                    MiniLoadingScreen()
                }
            // if the user wants to delete the shopping cart
            cartQuantity != null && cartQuantity == 0 ->
                AlertDialog(
                    onDismissRequest = { onDismissRequest() },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                onDismissRequest()
                            }
                        ) {
                            Text("Cancel")
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                onRemoveCart()
                            }
                        ) {
                            Text("Remove")
                        }
                    },
                    title = {Text("Confirm")},
                    text = {
                        Text("This will remove the product from your shopping cart.")
                    }
                )
            else ->
                ModalBottomSheet(
                    onDismissRequest = {
                        onDismissRequest()
                    }
                ) {
                    Column(
                        modifier = modifier
                    ) {
                        Text(
                            modifier = Modifier
                                .fillMaxWidth(),
                            text = "Choose a quantity",
                            fontSize = MaterialTheme.typography.titleLarge.fontSize
                        )

                        Spacer(
                            modifier = Modifier
                                .height(16.dp)
                                .fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                // Don't allow users to decrement when the quantity hits zero.
                                enabled = selectedQuantity > 0,
                                onClick = {
                                    decrementSelectedQuantity()
                                }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.outline_remove_24),
                                    contentDescription = "Remove"
                                )
                            }
                            // Note: - Only 'OutlinedTextField' can display error messages.
                            //       - Display error messages eith supporting text
                            OutlinedTextField(
                                value = selectedQuantityState,
                                onValueChange = {
                                    changeSelectedQuantityFromString(it)
                                },
                                label = { Text("Quantity") },
                                placeholder = { Text(if (productQuantity == 1) "1" else "Between 1 and $productQuantity inclusive") },
                                isError = exceptionUserInput != null,
                                // Use keyboardOptions to determine which type of user's input is accepted
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                // Note: Set 'singleLine' is true to allow only one line and hide the 'Return' key.
                                singleLine = true,
                                supportingText = {
                                    if (exceptionUserInput != null) {
                                        Text(exceptionUserInput?.message.toString())
                                    }
                                }
                            )
                            IconButton(
                                // Don't allow users to go beyond the product's quantity
                                enabled = selectedQuantity < productQuantity,
                                onClick = {
                                    incrementSelectedQuantity()
                                }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.outline_add_24),
                                    contentDescription = "Add"
                                )
                            }
                        }
                        Spacer(
                            modifier = Modifier
                                .height(16.dp)
                                .fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = {
                                    onDismissRequest()
                                },
                                colors = ButtonDefaults.filledTonalButtonColors()
                            ) {
                                Text("Cancel")
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            if (cartQuantity != null && selectedQuantity == 0) {
                                // Remove button
                                Button(
                                    onClick = {
                                        onRemoveCart()
                                    },
                                    enabled = exceptionUserInput == null && selectedQuantityState.isNotBlank()
                                ) {
                                    Text("Remove now")
                                }
                            } else {
                                // Add/Edit button
                                // Button will be displayed if the user is not editing the cart OR
                                // if the user is editing the cart and the quantity chosen is not zero (0)
                                Button(
                                    onClick = {
                                        if (cartQuantity != null) {
                                            onEditCart()
                                        } else {
                                            onAddCart()
                                        }
                                    },
                                    enabled = exceptionUserInput == null && selectedQuantityState.isNotBlank()
                                ) {
                                    Text(
                                        if (cartQuantity != null) {
                                            if(buy) "Edit then buy" else "Edit now"
                                        }
                                        else if (buy)
                                            "Buy"
                                        else
                                            "Add now"
                                    )
                                }
                            }
                        }
                    }
                }
        }
    }
}

/*@Preview(showBackground = true, name = "Cart quantity form - Light theme")
@Composable
fun Preview_CartQuantityForm_LightTheme() {
    SingleVendorECommerceSystemTheme {
        CartQuantityForm(
            productQuantity = 0,
            onDismissRequest = {}
        )
    }
}

@Preview(showBackground = true, name = "Cart quantity form - Dark theme")
@Composable
fun Preview_CartQuantityForm_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        CartQuantityForm(
            productQuantity = 0,
            onDismissRequest = {}
        )
    }
}*/