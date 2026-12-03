package com.example.svecs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.svecs.payment.PaymentHistory
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SingleVendorECommerceSystemTheme {
                PaymentHistory()
            }
        }
    }
}