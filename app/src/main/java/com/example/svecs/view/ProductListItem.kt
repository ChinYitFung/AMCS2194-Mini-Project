package com.example.svecs.view

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.svecs.order.logic.calculateDiscountedPrice
import com.example.svecs.order.logic.calculateTotalPrice
import com.example.svecs.order.logic.displayPrice
import com.example.svecs.product.logic.isProductOutOfStock
import com.example.svecs.productimage.model.ProductImage
import com.example.svecs.productimage.style.outOfStockColorFilter
import com.example.svecs.promotion.model.Promotion

@Composable
fun ProductListItem(
    productName: String,
    quantity: Int,
    price : Double,
    promotion : Promotion?,
    productImage: ProductImage?,
    cartQuantity: Int
) {
    // Variables
    ListItem(
        modifier = Modifier
            .fillMaxWidth(),
        leadingContent = {
            Base64ImageViewer(
                modifier = Modifier
                    .height(32.dp)
                    .clip(shape = MaterialTheme.shapes.small),
                imageBytes = productImage?.imageBytes,
                colorFilter = if(isProductOutOfStock(quantity))
                    outOfStockColorFilter() else
                    null
            )
        },
        content = {
            // Title of a product
            Text(
                text = productName
            )
        },
        supportingContent = {
            if(promotion == null) {
                Text(
                    text = if (isProductOutOfStock(quantity))
                        "Out of stock"
                    else
                        "${cartQuantity} × ${displayPrice(price)}"
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("${cartQuantity} × ")
                    Text(
                        textDecoration = TextDecoration.LineThrough,
                        text = displayPrice(price)
                    )
                    Text(" ${displayPrice(calculateDiscountedPrice(price, promotion.discountPercentage))}")
                }
            }
        },
        trailingContent = { // displaySmall
            Text(
                fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                text = if(isProductOutOfStock(quantity)) "" else displayPrice(
                    calculateTotalPrice(price, cartQuantity, promotion)
                )
            )
        }
    )
}