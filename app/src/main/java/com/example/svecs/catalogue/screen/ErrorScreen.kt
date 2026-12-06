package com.example.svecs.catalogue.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.svecs.R
import com.example.svecs.catalogue.error.ErrorType
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme

@Composable
fun ErrorScreen(
    modifier: Modifier = Modifier,
    exception: Exception,
    errorType: ErrorType = ErrorType.GENERIC,
    onRetry: () -> Unit
) {
    // Declares and initialises necessary variable(s)
    var showDialog by remember {mutableStateOf(false)}

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp),
        //.padding(innerPadding)
        //.padding(8.dp),
        // Note: Remember to use 'verticalArrangement' to sort things vertically on 'Column'.
        verticalArrangement = Arrangement.Center,    // Arrangement for vertical
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if(errorType.fatal) {
            Icon(
                painterResource(R.drawable.outline_sentiment_very_dissatisfied_24),
                contentDescription = "Critical error"
            )
        } else {
            Icon(
                painterResource(R.drawable.outline_sentiment_dissatisfied_24),
                contentDescription = "Sorry"
            )
        }
        // Displays an error screen whenever there is an error
        Text(
            text = errorType.errorMsg,
            textAlign = TextAlign.Center
        )
        Text(
            text = errorType.solution,
            textAlign = TextAlign.Center
        )
        // Adds a retry button if the user is allowed to retry
        if(errorType.canRetry) {
            Button(
                onClick = {
                    onRetry()
                }
            ) {
                Text("Retry")
            }
        }
        TextButton(
            onClick = {
                showDialog = true
            }
        ) {
            Text("View technical details")
        }
        ExceptionDetailsDialog(exception, showDialog, {
            showDialog = false
        })
    }
}

@Composable
fun ExceptionDetailsDialog(e : Exception, show : Boolean = LocalInspectionMode.current, onDismiss : () -> Unit) {
    // Declares necessary variable(s) for this alert dialog
    val scrollState = rememberScrollState()

    if(show) {
        AlertDialog(
            onDismissRequest = { onDismiss() },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDismiss()
                    }
                ) {
                    Text("Close")
                }
            },
            title = {Text("Technical error details")},
            text = {
                Text(
                    modifier = Modifier
                        .verticalScroll(scrollState),
                    text = e.stackTraceToString()
                )
            }
        )
    }
}

@Preview(showBackground = true, name = "Error screen - Light theme")
@Composable
fun Preview_ErrorScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        ErrorScreen(
            exception = Exception("Example error message"),
            errorType = ErrorType.UI_THREAD_ERROR,
            onRetry = {}
        )
    }
}

@Preview(showBackground = true, name = "Error screen - Dark theme")
@Composable
fun Preview_ErrorScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        ErrorScreen(
            exception = Exception("Example error message"),
            errorType = ErrorType.UI_THREAD_ERROR,
            onRetry = {}
        )
    }
}

/*@Preview(name = "Technical error details - Light theme")
@Composable
fun Preview_ExceptionDetailsDialog_LightTheme() {
    SingleVendorECommerceSystemTheme {
        ExceptionDetailsDialog(
            e = Exception("Error details here..."),
            onDismiss = {}
        )
    }
}

@Preview(name = "Technical error details - Dark theme")
@Composable
fun Preview_ExceptionDetailsDialog_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        ExceptionDetailsDialog(
            e = Exception("Error details here..."),
            onDismiss = {}
        )
    }
}*/