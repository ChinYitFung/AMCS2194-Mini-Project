package com.example.svecs.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ElevatedCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.svecs.data.ChiliSauceA
import com.example.svecs.product.logic.isProductOutOfStock
import com.example.svecs.productimage.model.ProductImage
import com.example.svecs.productimage.style.outOfStockColorFilter
import com.example.svecs.promotion.model.Promotion
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme
import java.time.LocalDate

@Composable
fun PromotionListItem(
    productName: String,
    quantity: Int,
    price : Double,
    promotion : Promotion?,
    productImage: ProductImage?,
    categoryName : String,
    currentDate: LocalDate, // Requires a date to be passed in to avoid inconsistencies of data
    onClick : () -> Unit = {}
) {
    ElevatedCard(
        modifier = Modifier
            .padding(4.dp)
            .clickable {
                onClick()
            }
    ) {
        Row {
            // The product's photo
            Base64ImageViewer(
                modifier = Modifier
                    .size(136.dp),
                    //.clip(shape = MaterialTheme.shapes.medium),
                imageBytes = productImage?.imageBytes,
                colorFilter = if (isProductOutOfStock(quantity))
                    outOfStockColorFilter() else
                    null,
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(4.dp))

            Column {
                // The description
                ProductBriefDetailsView(
                    modifier = Modifier.padding(8.dp),
                    productName = productName,
                    categoryName = categoryName,
                    quantity = quantity,
                    price = price,
                    promotion = promotion,
                    currentDate = currentDate
                )
            }
        }
    }
}

@Preview(name = "Promotion list item - Light theme")
@Composable
fun Preview_PromotionListItem_LightTheme() {
    SingleVendorECommerceSystemTheme() {
        PromotionListItem(
            productName = ChiliSauceA.product.productName,
            quantity = ChiliSauceA.product.quantity,
            price = ChiliSauceA.product.price,
            promotion = ChiliSauceA.promotion,
            productImage = ChiliSauceA.productImage,
            categoryName = ChiliSauceA.category.category.categoryName,
            currentDate = LocalDate.now(),
            onClick = {}
        )
    }
}

@Preview(name = "Promotion list item - Dark theme")
@Composable
fun Preview_PromotionListItem_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        PromotionListItem(
            productName = ChiliSauceA.product.productName,
            quantity = ChiliSauceA.product.quantity,
            price = ChiliSauceA.product.price,
            promotion = ChiliSauceA.promotion,
            productImage = ChiliSauceA.productImage,
            categoryName = ChiliSauceA.category.category.categoryName,
            currentDate = LocalDate.now(),
            onClick = {}
        )
    }
}