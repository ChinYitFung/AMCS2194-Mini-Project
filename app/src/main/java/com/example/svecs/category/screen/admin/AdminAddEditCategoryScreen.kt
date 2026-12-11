package com.example.svecs.category.screen.admin

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.svecs.R
import com.example.svecs.category.data.ChiliSauce
import com.example.svecs.category.logic.addCategory
import com.example.svecs.category.logic.deleteCategory
import com.example.svecs.category.logic.editCategory
import com.example.svecs.category.logic.fetchCategory
import com.example.svecs.error.enumerator.ErrorType
import com.example.svecs.error.screen.ErrorScreen
import com.example.svecs.navigation.AppBottomBar
import com.example.svecs.navigation.NavigationBarItem
import com.example.svecs.screen.common.LoadingScreen
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAddEditCategoryScreen(
    navController: NavHostController,
    categoryId: Int = 0,
    preview: Boolean = LocalInspectionMode.current
) {
    val isEditMode = categoryId > 0

    val supabaseUrl = stringResource(R.string.supabase_db_name)
    val supabaseKey = stringResource(R.string.supabase_db_key)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var isLoading by remember { mutableStateOf(isEditMode && !preview) }
    var isSubmitting by remember { mutableStateOf(false) }
    var exception: Exception? by remember { mutableStateOf(null) }
    var errorType: ErrorType? by remember { mutableStateOf(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var categoryName by remember { mutableStateOf(if (preview) ChiliSauce.category.categoryName else "") }
    var categoryNameError by remember { mutableStateOf(false) }

    LaunchedEffect(categoryId) {
        if (!preview && isEditMode) {
            try {
                val fetched = fetchCategory(supabaseUrl, supabaseKey, categoryId)
                if (fetched != null) {
                    categoryName = fetched.categoryName
                }
            } catch (e: Exception) {
                exception = e
                errorType = ErrorType.SUPABASE_ERROR
            } finally {
                isLoading = false
            }
        }
    }

    fun validateForm(): Boolean {
        return if (categoryName.isBlank()) {
            categoryNameError = true
            Toast.makeText(context, "Please enter a category name.", Toast.LENGTH_SHORT).show()
            false
        } else {
            categoryNameError = false
            true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Category" else "Add Category") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            painter = painterResource(R.drawable.outline_arrow_back_24),
                            contentDescription = "Go back"
                        )
                    }
                }
            )
        },
        bottomBar = {
            AppBottomBar(
                navController = navController,
                selectedDestination = NavigationBarItem.ADMINCATEGORYLISTSCREEN
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                isLoading -> LoadingScreen(modifier = Modifier.fillMaxSize())

                exception != null -> ErrorScreen(
                    modifier = Modifier.fillMaxSize(),
                    exception = exception!!,
                    errorType = errorType!!,
                    onRetry = {
                        scope.launch {
                            isLoading = true
                            exception = null
                            try {
                                val fetched = fetchCategory(supabaseUrl, supabaseKey, categoryId)
                                if (fetched != null) {
                                    categoryName = fetched.categoryName
                                }
                            } catch (e: Exception) {
                                exception = e
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                )

                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Category Details",
                        style = MaterialTheme.typography.titleMedium
                    )

                    OutlinedTextField(
                        value = categoryName,
                        onValueChange = {
                            categoryName = it
                            if (it.isNotBlank()) categoryNameError = false
                        },
                        label = { Text("Category Name *") },
                        isError = categoryNameError,
                        supportingText = { if (categoryNameError) Text("Category name is required") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSubmitting
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (!isEditMode) {
                        Button(
                            onClick = {
                                if (validateForm()) {
                                    scope.launch {
                                        isSubmitting = true
                                        try {
                                            val success = addCategory(
                                                supabaseUrl = supabaseUrl,
                                                supabaseKey = supabaseKey,
                                                categoryName = categoryName.trim()
                                            )
                                            if (success) {
                                                Toast.makeText(context, "Category added successfully", Toast.LENGTH_SHORT).show()
                                                navController.popBackStack()
                                            }
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Failed to add category: ${e.message}", Toast.LENGTH_LONG).show()
                                        } finally {
                                            isSubmitting = false
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            enabled = !isSubmitting
                        ) {
                            Text(if (isSubmitting) "Adding..." else "Add now")
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (validateForm()) {
                                        scope.launch {
                                            isSubmitting = true
                                            try {
                                                val success = editCategory(
                                                    supabaseUrl = supabaseUrl,
                                                    supabaseKey = supabaseKey,
                                                    categoryId = categoryId,
                                                    categoryName = categoryName.trim()
                                                )
                                                if (success) {
                                                    Toast.makeText(context, "Category updated successfully", Toast.LENGTH_SHORT).show()
                                                    navController.popBackStack()
                                                }
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Failed to edit category: ${e.message}", Toast.LENGTH_LONG).show()
                                            } finally {
                                                isSubmitting = false
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                enabled = !isSubmitting
                            ) {
                                Text(if (isSubmitting) "Updating..." else "Edit now")
                            }

                            Button(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                enabled = !isSubmitting
                            ) {
                                Text("Delete")
                            }
                        }
                    }
                }
            }

            // Delete Dialog for Edit Mode
            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Delete Category") },
                    text = { Text("Are you sure you want to delete this category?") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showDeleteDialog = false
                                scope.launch {
                                    isSubmitting = true
                                    try {
                                        val success = deleteCategory(
                                            supabaseUrl = supabaseUrl,
                                            supabaseKey = supabaseKey,
                                            categoryId = categoryId
                                        )
                                        if (success) {
                                            Toast.makeText(context, "Category deleted successfully", Toast.LENGTH_SHORT).show()
                                            navController.popBackStack()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Failed to delete category: ${e.message}", Toast.LENGTH_LONG).show()
                                    } finally {
                                        isSubmitting = false
                                    }
                                }
                            }
                        ) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Admin Add Category Screen - Light Theme")
@Composable
fun Preview_AdminAddCategoryScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        AdminAddEditCategoryScreen(
            navController = rememberNavController(),
            categoryId = 0
        )
    }
}

@Preview(showBackground = true, name = "Admin Edit Category Screen - Light Theme")
@Composable
fun Preview_AdminEditCategoryScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        AdminAddEditCategoryScreen(
            navController = rememberNavController(),
            categoryId = 1
        )
    }
}

@Preview(showBackground = true, name = "Admin Edit Category Screen - Dark Theme")
@Composable
fun Preview_AdminEditCategoryScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        AdminAddEditCategoryScreen(
            navController = rememberNavController(),
            categoryId = 1
        )
    }
}
