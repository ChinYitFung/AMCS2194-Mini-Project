package com.example.svecs.payment

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.svecs.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentMethodPopup(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
) {
    Dialog(onDismissRequest = { onDismissRequest() }) {
        PaymentMethodPopup_Card(
            onDismissRequest = onDismissRequest,
            onConfirmation = onConfirmation
        )
    }
}

@Composable
fun PaymentMethodPopup_Card(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
) {
    val radioOptions = listOf("Credit Card", "E-Wallet")
    val (selectedOption, onOptionSelected) = remember { mutableStateOf(radioOptions[0]) }
    var currentStep by remember { mutableIntStateOf(0) } // 0 = Select Method, 1 = Form / QR

    if (currentStep == 0) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
        ) {
            Text(
                modifier = Modifier.padding(24.dp),
                text = "Choose Payment Method",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(5.dp))

            Column(
                modifier = Modifier
                    .selectableGroup()
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                radioOptions.forEach { text ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = (text == selectedOption),
                                onClick = { onOptionSelected(text) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (text == selectedOption),
                            onClick = null
                        )
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }
                }
            }

            // Action buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { onDismissRequest() }) {
                    Text("Cancel")
                }
                Button(onClick = { currentStep = 1 }) {
                    Text("Next")
                }
            }
        }
    } else {
        if (selectedOption == "Credit Card") {
            CreditCardPaymentForm(
                onBack = { currentStep = 0 },
                onConfirmation = onConfirmation
            )
        } else {
            EWalletPaymentForm(
                onBack = { currentStep = 0 },
                onConfirmation = onConfirmation
            )
        }
    }
}

@Composable
fun CreditCardPaymentForm(
    onBack: () -> Unit,
    onConfirmation: () -> Unit
) {
    var cardName by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }

    // Track whether the user has attempted to submit
    var showErrors by remember { mutableStateOf(false) }

    // Validation checks (using isBlank() catches spaces-only input too)
    val isNameValid = cardName.isNotBlank()
    val isNumberValid = cardNumber.isNotBlank()
    val isExpiryValid = expiryDate.isNotBlank()
    val isCvvValid = cvv.isNotBlank()
    val isFormValid = isNameValid && isNumberValid && isExpiryValid && isCvvValid

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "Credit / Debit Card Details",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = cardName,
                onValueChange = { cardName = it },
                label = { Text("Cardholder Name") },
                placeholder = { Text("e.g. John Doe") },
                isError = showErrors && !isNameValid,
                supportingText = {
                    if (showErrors && !isNameValid) {
                        Text("Name is required")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = cardNumber,
                onValueChange = { cardNumber = it },
                label = { Text("Card Number") },
                placeholder = { Text("1234 5678 9012 3456") },
                isError = showErrors && !isNumberValid,
                supportingText = {
                    if (showErrors && !isNumberValid) {
                        Text("Card number is required")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = expiryDate,
                    onValueChange = { expiryDate = it },
                    label = { Text("Expiry Date") },
                    placeholder = { Text("MM/YY") },
                    isError = showErrors && !isExpiryValid,
                    supportingText = {
                        if (showErrors && !isExpiryValid) {
                            Text("Required")
                        }
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = cvv,
                    onValueChange = { cvv = it },
                    label = { Text("CVV") },
                    placeholder = { Text("123") },
                    isError = showErrors && !isCvvValid,
                    supportingText = {
                        if (showErrors && !isCvvValid) {
                            Text("Required")
                        }
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text("Back")
                }
                Button(
                    onClick = {
                        if (isFormValid) {
                            onConfirmation()
                        } else {
                            showErrors = true
                        }
                    }
                ) {
                    Text("Pay Now")
                }
            }
        }
    }
}

@Composable
fun EWalletPaymentForm(
    onBack: () -> Unit,
    onConfirmation: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Scan QR Code to Pay",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            Image(
                painter = painterResource(R.drawable.my_qr_code),
                contentDescription = "QR Code",
                modifier = Modifier.size(200.dp ),
                alignment = Alignment.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Open your mobile banking or e-wallet app and scan the QR code above to complete your payment.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text("Back")
                }
                Button(onClick = onConfirmation) {
                    Text("I Have Paid")
                }
            }
        }
    }
}

@Preview
@Composable
fun PaymentMethodPopup_Preview() {
    PaymentMethodPopup_Card(onDismissRequest = {}, onConfirmation = {})
}

@Preview
@Composable
fun EWalletPaymentForm_Preview() {
    EWalletPaymentForm(onBack = {}, onConfirmation = {})
}
