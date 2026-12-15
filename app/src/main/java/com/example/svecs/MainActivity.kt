package com.example.svecs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.svecs.auth.SignInScreen
import com.example.svecs.customerManagement.customerUI.CustomerViewModel
import com.example.svecs.customerManagement.customerUI.RegisterAccountScreen
import com.example.svecs.navigation.AppNavigationGraph
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SingleVendorECommerceSystemTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppScreen()
                }
            }
        }
    }
}

@Composable
fun MainAppScreen() {
    val customerViewModel: CustomerViewModel = viewModel()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        customerViewModel.checkPersistentLogin(context)
    }

    // Screen state when not logged in: 0 = SignIn, 1 = Register
    var authScreenState by remember { mutableIntStateOf(0) }

    if (!customerViewModel.isLoggedIn) {
        when (authScreenState) {
            0 -> SignInScreen(
                viewModel = customerViewModel,
                onSignInSuccess = {
                    // Sign in success -> isLoggedIn becomes true -> enters AppNavigationGraph (HomePage)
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
        // --- MAIN APP (HomePage & Navigation Graph - Only accessible AFTER SignIn) ---
        AppNavigationGraph(customerViewModel = customerViewModel)
    }
}
