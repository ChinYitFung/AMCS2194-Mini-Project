package com.example.singlevendore_commercesystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.singlevendore_commercesystem.payment.PaymentHistory
import com.example.singlevendore_commercesystem.ui.theme.SingleVendorECommerceSystemTheme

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