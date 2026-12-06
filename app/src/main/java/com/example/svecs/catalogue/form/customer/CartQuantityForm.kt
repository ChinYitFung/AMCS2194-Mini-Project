package com.example.svecs.catalogue.form.customer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.svecs.R
import com.example.svecs.catalogue.logic.validation.isInputQuantityValid
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartQuantityForm(
    productQuantity: Int,
    cartQuantity: Int? = null,  // if the product has been added to cart
    show : Boolean = LocalInspectionMode.current,
    buy: Boolean = false,
    onDismissRequest: () -> Unit
) {
    // Declares and initialises necessary variables
    var selectedQuantity by remember { mutableStateOf(cartQuantity ?: 0) }
    // Don't leave 'selectedQuantityState' blank, otherwise the GUI will crash.
    // Note: Making a variable editable must be a mutable UI state.
    var selectedQuantityState by remember { if(cartQuantity == null) mutableStateOf("") else mutableStateOf(selectedQuantity.toString()) }
    // Use 'Exception' objects to detect errors
    var exception : Exception? = remember {null}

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
                exception = null
            }
        } catch(e : Exception) {
            // Checks whether the user enters a double
            // Note: Don't block the UI states that handle user's input with data validation!
            exception = e
        }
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
        onDismissRequest()
        // Resets the values back to the originals
        selectedQuantity = cartQuantity ?: 0
        selectedQuantityState = if(cartQuantity == null) "" else selectedQuantity.toString()
    }

    if(show) {
        ModalBottomSheet(
            onDismissRequest = {
                onCancel()
            }
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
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
                        isError = exception != null,
                        // Use keyboardOptions to determine which type of user's input is accepted
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        // Note: Set 'singleLine' is true to allow only one line and hide the 'Return' key.
                        singleLine = true,
                        supportingText = {
                            if (exception != null) {
                                Text(exception?.message.toString())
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
                            onCancel()
                        },
                        colors = ButtonDefaults.filledTonalButtonColors()
                    ) {
                        Text("Cancel")
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    if(cartQuantity != null && selectedQuantity == 0) {
                        // Remove button
                        Button(
                            onClick = {
                                onDismissRequest()
                            },
                            enabled = exception == null && selectedQuantityState.isNotBlank()
                        ) {
                            Text("Remove now")
                        }
                    }
                    else {    // Add/Edit button
                        // Button will be displayed if the user is not editing the cart OR
                        // if the user is editing the cart and the quantity chosen is not zero (0)
                        Button(
                            onClick = {
                                onDismissRequest()
                            },
                            enabled = exception == null && selectedQuantityState.isNotBlank()
                        ) {
                            Text(if (cartQuantity != null) "Buy now" else if (buy) "Buy" else "Add now")
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Cart quantity form - Light theme")
@Composable
fun Preview_CartQuantityForm_LightTheme() {
    SingleVendorECommerceSystemTheme() {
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
}