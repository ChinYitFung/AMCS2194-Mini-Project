package com.example.singlevendore_commercesystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.singlevendore_commercesystem.ui.customer.CustomerProfileScreen
import com.example.singlevendore_commercesystem.ui.customer.CustomerViewModel
import com.example.singlevendore_commercesystem.ui.customer.RegisterAccountScreen
import com.example.singlevendore_commercesystem.ui.customer.SignInScreen
import com.example.singlevendore_commercesystem.ui.theme.SingleVendorECommerceSystemTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SingleVendorECommerceSystemTheme {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen() {
    val customerViewModel = remember { CustomerViewModel() }

    // Screen state when not logged in: 0 = SignIn, 1 = Register
    var authScreenState by remember { mutableIntStateOf(0) }

    // Tab state when logged in: 0 = Profile, 1 = Review Popup
    var mainTabState by remember { mutableIntStateOf(0) }

    if (!customerViewModel.isLoggedIn) {
        // --- AUTHENTICATION FLOW (Requires SignIn before entering App) ---
        when (authScreenState) {
            0 -> SignInScreen(
                viewModel = customerViewModel,
                onSignInSuccess = {
                    // Sign in success -> Enters main app
                },
                onNavigateToRegister = {
                    customerViewModel.clearMessages()
                    authScreenState = 1
                }
            )
            1 -> RegisterAccountScreen(
                viewModel = customerViewModel,
                onNavigateToLoginOrProfile = {
                    customerViewModel.clearMessages()
                    authScreenState = 0
                }
            )
        }
    } else {
        // --- MAIN APP FLOW (After successful SignIn) ---
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = mainTabState == 0,
                        onClick = { mainTabState = 0 },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile") }
                    )
                    NavigationBarItem(
                        selected = mainTabState == 1,
                        onClick = { mainTabState = 1 },
                        icon = { Icon(Icons.Default.RateReview, contentDescription = "Review") },
                        label = { Text("Review Popup") }
                    )
                }
            }
        ) { innerPadding ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                color = MaterialTheme.colorScheme.background
            ) {
                when (mainTabState) {
                    0 -> CustomerProfileScreen(
                        viewModel = customerViewModel,
                        onNavigateToRegister = {
                            authScreenState = 1
                        },
                        onNavigateToSignIn = {
                            authScreenState = 0
                        }
                    )
                    1 -> Column(modifier = Modifier.fillMaxSize()) {
                        ProductReviewCard()
                    }
                }
            }
        }
    }
}
