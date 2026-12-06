package com.example.svecs.search.card.customer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.svecs.catalogue.data.search.SearchResults
import com.example.svecs.catalogue.view.Base64ImageViewer
import com.example.svecs.catalogue.logic.search.product.Product
import com.example.svecs.catalogue.view.ProductBriefDetailsView
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme
import java.time.LocalDate

@Composable
fun SearchResultCard(
    product: Product,
    currentDate: LocalDate = LocalDate.now(),
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .padding(4.dp)
            .clickable {
                onClick()
            }
    ) {
        /*
        // for debugging
        Text(LocalDate.now().dayOfMonth.toString())
        Text(LocalDate.now().monthValue.toString())
        Text(LocalDate.now().year.toString())
        Text(product.promotion.startDate.day.toString())
        Text(product.promotion.startDate.month.toString())
        Text(product.promotion.startDate.year.toString())
        Text(product.promotion.endDate.day.toString())
        Text(product.promotion.endDate.month.toString())
        Text(product.promotion.endDate.year.toString())
        Text(currentDate.toKotlinLocalDate().equals(product.promotion.startDate).toString())
        Text(currentDate.toKotlinLocalDate().equals(product.promotion.endDate).toString())
        */

        // The product's photo
        Base64ImageViewer(
            modifier = Modifier.fillMaxWidth(),
            imageBytes = product.productImage?.imageBytes
        )

        // The description
        ProductBriefDetailsView(
            modifier = Modifier.padding(8.dp),
            productName = product.productName,
            categoryName = product.category.categoryName,
            quantity = product.quantity,
            price = product.price,
            promotion = product.promotion,
            currentDate = currentDate
        )
    }
}

// Checks whether the promotion has started and ended
// Note: Remember to convert Java's 'LocalDate' to Kotlin's 'LocalDate'.
fun isPromotionAvailable(currentDate: LocalDate, startDate: LocalDate, endDate: LocalDate) : Boolean {
    return (currentDate.isEqual(startDate) || currentDate.isAfter(startDate)) &&
            (currentDate.isBefore(endDate) || currentDate.isEqual(endDate))
}

@Preview(name = "Promotion card - Light theme")
@Composable
fun Preview_SearchResultCard_LightTheme() {
    SingleVendorECommerceSystemTheme {
        SearchResultCard(
            product = SearchResults.chiliSauceA,
            onClick = {}
        )
    }
}

@Preview(name = "Promotion card - Dark theme")
@Composable
fun Preview_SearchResultCard_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        SearchResultCard(
            product = SearchResults.chiliSauceA,
            onClick = {}
        )
    }
}