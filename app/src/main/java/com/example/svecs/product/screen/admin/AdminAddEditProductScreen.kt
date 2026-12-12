package com.example.svecs.product.screen.admin

import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.svecs.R
import com.example.svecs.category.logic.fetchCategories
import com.example.svecs.category.model.Category
import com.example.svecs.data.ChiliSauceA
import com.example.svecs.error.enumerator.ErrorType
import com.example.svecs.error.screen.ErrorScreen
import com.example.svecs.navigation.AppBottomBar
import com.example.svecs.navigation.NavigationBarItem
import com.example.svecs.product.logic.addProduct
import com.example.svecs.product.logic.deleteProduct
import com.example.svecs.product.logic.editProduct
import com.example.svecs.product.logic.fetchProductDetailById
import com.example.svecs.screen.common.LoadingScreen
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme
import com.example.svecs.view.Base64ImageViewer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import java.io.ByteArrayOutputStream
import java.util.Calendar

import androidx.compose.material3.ExposedDropdownMenuAnchorType
import com.example.svecs.data.ChiliSauceC

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAddEditProductScreen(
    navController: NavHostController,
    productId: Int = 0,
    preview: Boolean = LocalInspectionMode.current
) {
    val isEditMode = productId > 0

    val supabaseUrl = stringResource(R.string.supabase_db_name)
    val supabaseKey = stringResource(R.string.supabase_db_key)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Screen State
    var isLoading by remember { mutableStateOf(isEditMode && !preview) }
    var isSubmitting by remember { mutableStateOf(false) }
    var exception: Exception? by remember { mutableStateOf(null) }
    var errorType: ErrorType? by remember { mutableStateOf(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Form Fields
    var imageBytes by remember { mutableStateOf<String?>(if (preview) ChiliSauceC.productImage.imageBytes else null) }
    var productName by remember { mutableStateOf(if (preview) ChiliSauceA.product.productName else "") }
    var selectedCategory by remember { mutableStateOf<Category?>(if (preview) ChiliSauceA.category.category else null) }
    var quantityText by remember { mutableStateOf(if (preview) ChiliSauceA.product.quantity.toString() else "") }
    var priceText by remember { mutableStateOf(if (preview) ChiliSauceA.product.price.toString() else "") }
    var productDescription by remember { mutableStateOf(if (preview) ChiliSauceA.product.productDescription ?: "" else "") }
    var discountPercentageText by remember { mutableStateOf(if (preview && ChiliSauceA.promotion != null) (ChiliSauceA.promotion.discountPercentage * 100).toString() else "") }
    var startDateText by remember { mutableStateOf(if (preview && ChiliSauceA.promotion != null) ChiliSauceA.promotion.startDate.toString() else "") }
    var endDateText by remember { mutableStateOf(if (preview && ChiliSauceA.promotion != null) ChiliSauceA.promotion.endDate.toString() else "") }

    // Validation state
    var productNameError by remember { mutableStateOf(false) }
    var categoryError by remember { mutableStateOf(false) }
    var quantityError by remember { mutableStateOf(false) }
    var priceError by remember { mutableStateOf(false) }

    var discountError by remember { mutableStateOf(false) }
    var discountErrorMsg by remember { mutableStateOf("") }
    var startDateError by remember { mutableStateOf(false) }
    var startDateErrorMsg by remember { mutableStateOf("") }
    var endDateError by remember { mutableStateOf(false) }
    var endDateErrorMsg by remember { mutableStateOf("") }

    val hasAnyPromotionField = discountPercentageText.isNotBlank() || startDateText.isNotBlank() || endDateText.isNotBlank()

    // Category Dropdown state
    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
    var categoryExpanded by remember { mutableStateOf(false) }

    // Image Picker Launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                if (bitmap != null) {
                    val outputStream = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
                    val bytes = outputStream.toByteArray()
                    imageBytes = Base64.encodeToString(bytes, Base64.NO_WRAP)
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error processing image: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Load Initial Data (Categories & Existing Product if edit)
    LaunchedEffect(productId) {
        if (!preview) {
            try {
                // Fetch categories
                val fetchedCategories = fetchCategories(supabaseUrl, supabaseKey)
                if (fetchedCategories != null) {
                    categories = fetchedCategories
                }

                // If editing, fetch existing product detail
                if (isEditMode) {
                    val productDetail = fetchProductDetailById(supabaseUrl, supabaseKey, productId)
                    if (productDetail != null) {
                        productName = productDetail.productName
                        productDescription = productDetail.productDescription ?: ""
                        quantityText = productDetail.quantity.toString()
                        priceText = productDetail.price.toString()
                        selectedCategory = productDetail.category
                        imageBytes = productDetail.productImage?.imageBytes
                        if (productDetail.promotion != null) {
                            discountPercentageText = (productDetail.promotion.discountPercentage * 100).toString()
                            startDateText = productDetail.promotion.startDate.toString()
                            endDateText = productDetail.promotion.endDate.toString()
                        }
                    }
                }
            } catch (e: Exception) {
                exception = e
                errorType = ErrorType.SUPABASE_ERROR
            } finally {
                isLoading = false
            }
        }
    }

    // Helper DatePickerDialog launchers
    fun showDatePicker(initialDateStr: String, onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        if (initialDateStr.isNotBlank()) {
            try {
                val parts = initialDateStr.split("-")
                if (parts.size == 3) {
                    calendar.set(Calendar.YEAR, parts[0].toInt())
                    calendar.set(Calendar.MONTH, parts[1].toInt() - 1)
                    calendar.set(Calendar.DAY_OF_MONTH, parts[2].toInt())
                }
            } catch (_: Exception) {}
        }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val formatted = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
                onDateSelected(formatted)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    // Form Validation Function
    fun validateForm(): Boolean {
        var isValid = true

        if (productName.isBlank()) {
            productNameError = true
            isValid = false
        } else {
            productNameError = false
        }

        if (selectedCategory == null) {
            categoryError = true
            isValid = false
        } else {
            categoryError = false
        }

        val qty = quantityText.toIntOrNull()
        if (qty == null || qty < 0) {
            quantityError = true
            isValid = false
        } else {
            quantityError = false
        }

        val prc = priceText.toDoubleOrNull()
        if (prc == null || prc <= 0) {
            priceError = true
            isValid = false
        } else {
            priceError = false
        }

        // Promotion validation: if ANY field is entered, ALL 3 promotion fields become mandatory
        if (hasAnyPromotionField) {
            val discount = discountPercentageText.toDoubleOrNull()
            if (discountPercentageText.isBlank()) {
                discountError = true
                discountErrorMsg = "Discount percentage is required"
                isValid = false
            } else if (discount == null || discount <= 0 || discount > 100) {
                discountError = true
                discountErrorMsg = "Enter a valid percentage (1-100%)"
                isValid = false
            } else {
                discountError = false
                discountErrorMsg = ""
            }

            var parsedStartDate: LocalDate? = null
            if (startDateText.isBlank()) {
                startDateError = true
                startDateErrorMsg = "Start date is required"
                isValid = false
            } else {
                try {
                    parsedStartDate = LocalDate.parse(startDateText.trim())
                    startDateError = false
                    startDateErrorMsg = ""
                } catch (e: Exception) {
                    startDateError = true
                    startDateErrorMsg = "Invalid date format (YYYY-MM-DD)"
                    isValid = false
                }
            }

            var parsedEndDate: LocalDate? = null
            if (endDateText.isBlank()) {
                endDateError = true
                endDateErrorMsg = "End date is required"
                isValid = false
            } else {
                try {
                    parsedEndDate = LocalDate.parse(endDateText.trim())
                    endDateError = false
                    endDateErrorMsg = ""
                } catch (e: Exception) {
                    endDateError = true
                    endDateErrorMsg = "Invalid date format (YYYY-MM-DD)"
                    isValid = false
                }
            }

            if (parsedStartDate != null && parsedEndDate != null && !startDateError && !endDateError) {
                if (parsedEndDate < parsedStartDate) {
                    endDateError = true
                    endDateErrorMsg = "End date cannot be before start date"
                    isValid = false
                }
            }
        } else {
            discountError = false
            startDateError = false
            endDateError = false
            discountErrorMsg = ""
            startDateErrorMsg = ""
            endDateErrorMsg = ""
        }

        if (!isValid) {
            Toast.makeText(context, "Please correct mandatory fields.", Toast.LENGTH_SHORT).show()
        }

        return isValid
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Product" else "Add Product") },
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
                selectedDestination = NavigationBarItem.PRODUCTS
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
                                val fetchedCategories = fetchCategories(supabaseUrl, supabaseKey)
                                if (fetchedCategories != null) categories = fetchedCategories
                                if (isEditMode) {
                                    val detail = fetchProductDetailById(supabaseUrl, supabaseKey, productId)
                                    if (detail != null) {
                                        productName = detail.productName
                                        productDescription = detail.productDescription ?: ""
                                        quantityText = detail.quantity.toString()
                                        priceText = detail.price.toString()
                                        selectedCategory = detail.category
                                        imageBytes = detail.productImage?.imageBytes
                                        if (detail.promotion != null) {
                                            discountPercentageText = (detail.promotion.discountPercentage * 100).toString()
                                            startDateText = detail.promotion.startDate.toString()
                                            endDateText = detail.promotion.endDate.toString()
                                        }
                                    }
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
                    // --- Product Image Section ---
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Product Image (Optional)",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.align(Alignment.Start)
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Base64ImageViewer(
                                modifier = Modifier
                                    .height(140.dp)
                                    .clip(MaterialTheme.shapes.medium),
                                imageBytes = imageBytes
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { imagePickerLauncher.launch("image/*") },
                                    enabled = !isSubmitting
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.outline_add_24),
                                        contentDescription = null
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (imageBytes.isNullOrBlank()) "Choose Image" else "Change Image")
                                }

                                if (!imageBytes.isNullOrBlank()) {
                                    OutlinedButton(
                                        onClick = { imageBytes = null },
                                        enabled = !isSubmitting
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.outline_close_24),
                                            contentDescription = null
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Remove")
                                    }
                                }
                            }
                        }
                    }

                    // --- Mandatory Details Section ---
                    Text(
                        text = "Product Details",
                        style = MaterialTheme.typography.titleMedium
                    )

                    // Product Name
                    OutlinedTextField(
                        value = productName,
                        onValueChange = {
                            productName = it
                            if (it.isNotBlank()) productNameError = false
                        },
                        label = { Text("Product Name *") },
                        isError = productNameError,
                        supportingText = { if (productNameError) Text("Name is required") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSubmitting
                    )

                    // Category Dropdown
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = !categoryExpanded && !isSubmitting }
                    ) {
                        OutlinedTextField(
                            value = selectedCategory?.categoryName ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category *") },
                            placeholder = { Text("Select a Category") },
                            isError = categoryError,
                            supportingText = { if (categoryError) Text("Category is required") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                            enabled = !isSubmitting
                        )
                        DropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false }
                        ) {
                            if (categories.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("No categories available") },
                                    onClick = { categoryExpanded = false },
                                    enabled = false
                                )
                            } else {
                                categories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat.categoryName) },
                                        onClick = {
                                            selectedCategory = cat
                                            categoryError = false
                                            categoryExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Quantity and Price Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = quantityText,
                            onValueChange = {
                                quantityText = it
                                if (it.toIntOrNull() != null && it.toInt() >= 0) quantityError = false
                            },
                            label = { Text("Quantity *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = quantityError,
                            supportingText = { if (quantityError) Text("Valid quantity >= 0 required") },
                            modifier = Modifier.weight(1f),
                            enabled = !isSubmitting
                        )

                        OutlinedTextField(
                            value = priceText,
                            onValueChange = {
                                priceText = it
                                if (it.toDoubleOrNull() != null && it.toDouble() > 0) priceError = false
                            },
                            label = { Text("Price (RM) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            isError = priceError,
                            supportingText = { if (priceError) Text("Valid price > 0 required") },
                            modifier = Modifier.weight(1f),
                            enabled = !isSubmitting
                        )
                    }

                    // Description
                    OutlinedTextField(
                        value = productDescription,
                        onValueChange = { productDescription = it },
                        label = { Text("Description (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        enabled = !isSubmitting
                    )

                    // --- Promotion Section ---
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (hasAnyPromotionField) "Promotion Details (All 3 fields required)" else "Promotion Details (Optional)",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (hasAnyPromotionField) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )

                            // Discount Percentage
                            OutlinedTextField(
                                value = discountPercentageText,
                                onValueChange = {
                                    discountPercentageText = it
                                    if (discountError) discountError = false
                                },
                                label = { Text(if (hasAnyPromotionField) "Discount Percentage (%) *" else "Discount Percentage (%)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                isError = discountError,
                                supportingText = { if (discountError) Text(discountErrorMsg) },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !isSubmitting
                            )

                            // Start Date
                            OutlinedTextField(
                                value = startDateText,
                                onValueChange = {
                                    startDateText = it
                                    if (startDateError) startDateError = false
                                },
                                label = { Text(if (hasAnyPromotionField) "Start Date (YYYY-MM-DD) *" else "Start Date (YYYY-MM-DD)") },
                                isError = startDateError,
                                supportingText = { if (startDateError) Text(startDateErrorMsg) },
                                modifier = Modifier.fillMaxWidth(),
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            showDatePicker(startDateText) {
                                                startDateText = it
                                                if (startDateError) startDateError = false
                                            }
                                        },
                                        enabled = !isSubmitting
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.outline_percent_discount_24),
                                            contentDescription = "Pick Start Date"
                                        )
                                    }
                                },
                                enabled = !isSubmitting
                            )

                            // End Date
                            OutlinedTextField(
                                value = endDateText,
                                onValueChange = {
                                    endDateText = it
                                    if (endDateError) endDateError = false
                                },
                                label = { Text(if (hasAnyPromotionField) "End Date (YYYY-MM-DD) *" else "End Date (YYYY-MM-DD)") },
                                isError = endDateError,
                                supportingText = { if (endDateError) Text(endDateErrorMsg) },
                                modifier = Modifier.fillMaxWidth(),
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            showDatePicker(endDateText) {
                                                endDateText = it
                                                if (endDateError) endDateError = false
                                            }
                                        },
                                        enabled = !isSubmitting
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.outline_percent_discount_24),
                                            contentDescription = "Pick End Date"
                                        )
                                    }
                                },
                                enabled = !isSubmitting
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // --- Buttons Section ---
                    if (!isEditMode) {
                        // Create mode: "Add now" button
                        Button(
                            onClick = {
                                if (validateForm()) {
                                    scope.launch {
                                        isSubmitting = true
                                        try {
                                            val discount = discountPercentageText.toDoubleOrNull()
                                            val startDate = if (startDateText.isNotBlank()) try { LocalDate.parse(startDateText) } catch (_: Exception) { null } else null
                                            val endDate = if (endDateText.isNotBlank()) try { LocalDate.parse(endDateText) } catch (_: Exception) { null } else null

                                            val success = addProduct(
                                                supabaseUrl = supabaseUrl,
                                                supabaseKey = supabaseKey,
                                                productName = productName.trim(),
                                                productDescription = productDescription.ifBlank { null },
                                                categoryId = selectedCategory?.categoryId,
                                                quantity = quantityText.toInt(),
                                                price = priceText.toDouble(),
                                                imageBytes = imageBytes,
                                                discountPercentage = discount?.div(100),
                                                startDate = startDate,
                                                endDate = endDate
                                            )
                                            if (success) {
                                                Toast.makeText(context, "Product added successfully", Toast.LENGTH_SHORT).show()
                                                navController.popBackStack()
                                            }
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Failed to add product: ${e.message}", Toast.LENGTH_LONG).show()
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
                        // Edit mode: "Edit now" and "Delete" buttons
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
                                                val discount = discountPercentageText.toDoubleOrNull()
                                                val startDate = if (startDateText.isNotBlank()) try { LocalDate.parse(startDateText) } catch (_: Exception) { null } else null
                                                val endDate = if (endDateText.isNotBlank()) try { LocalDate.parse(endDateText) } catch (_: Exception) { null } else null

                                                val success = editProduct(
                                                    supabaseUrl = supabaseUrl,
                                                    supabaseKey = supabaseKey,
                                                    productId = productId,
                                                    productName = productName.trim(),
                                                    productDescription = productDescription.ifBlank { null },
                                                    categoryId = selectedCategory?.categoryId,
                                                    quantity = quantityText.toInt(),
                                                    price = priceText.toDouble(),
                                                    imageBytes = imageBytes,
                                                    discountPercentage = discount?.div(100),
                                                    startDate = startDate,
                                                    endDate = endDate
                                                )
                                                if (success) {
                                                    Toast.makeText(context, "Product updated successfully", Toast.LENGTH_SHORT).show()
                                                    navController.popBackStack()
                                                }
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Failed to edit product: ${e.message}", Toast.LENGTH_LONG).show()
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

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Delete Dialog for Edit Mode
            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Delete Product") },
                    text = { Text("Are you sure you want to delete this product?") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showDeleteDialog = false
                                scope.launch {
                                    isSubmitting = true
                                    try {
                                        val success = deleteProduct(
                                            supabaseUrl = supabaseUrl,
                                            supabaseKey = supabaseKey,
                                            productId = productId
                                        )
                                        if (success) {
                                            Toast.makeText(context, "Product deleted successfully", Toast.LENGTH_SHORT).show()
                                            navController.popBackStack()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Failed to delete product: ${e.message}", Toast.LENGTH_LONG).show()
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

@Preview(showBackground = true, name = "Admin Add Product Screen - Light Theme")
@Composable
fun Preview_AdminAddProductScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        AdminAddEditProductScreen(
            navController = rememberNavController(),
            productId = 0
        )
    }
}

@Preview(showBackground = true, name = "Admin Edit Product Screen - Light Theme")
@Composable
fun Preview_AdminEditProductScreen_LightTheme() {
    SingleVendorECommerceSystemTheme {
        AdminAddEditProductScreen(
            navController = rememberNavController(),
            productId = 1
        )
    }
}

@Preview(showBackground = true, name = "Admin Edit Product Screen - Dark Theme")
@Composable
fun Preview_AdminEditProductScreen_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        AdminAddEditProductScreen(
            navController = rememberNavController(),
            productId = 1
        )
    }
}
