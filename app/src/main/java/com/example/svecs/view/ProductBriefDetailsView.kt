package com.example.svecs.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.svecs.category.data.ChiliSauce
import com.example.svecs.data.ChiliSauceA
import com.example.svecs.order.logic.calculateDiscountedPrice
import com.example.svecs.order.logic.displayPrice
import com.example.svecs.product.logic.isProductLowInStock
import com.example.svecs.product.logic.isProductOutOfStock
import com.example.svecs.promotion.model.Promotion
import com.example.svecs.search.card.customer.isPromotionAvailable
import com.example.svecs.ui.theme.SingleVendorECommerceSystemTheme
import kotlinx.datetime.toJavaLocalDate
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

@Composable
fun ProductBriefDetailsView(
    modifier: Modifier = Modifier,
    productName: String,
    categoryName: String,
    quantity: Int,
    price: Double,
    promotion: Promotion?,
    currentDate: LocalDate = LocalDate.now()
) {
    // GUI
    val modifier_circularChips = Modifier
        //.padding(6.dp)
        .clip(CircleShape)
    val modifier_circularChips_text = Modifier
        .padding(6.dp)

    Column(
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Category of a product
            // Note: You cannot append an extension function to a 'Modifier' to apply new styles!
            Box(
                modifier = modifier_circularChips
                    .background(MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Text(
                    modifier = modifier_circularChips_text,
                    text = categoryName,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            // Checks whether the product is out of stock
            if(isProductOutOfStock(quantity)) {
                // Leaves a space between the chips
                Spacer(modifier = Modifier.width(4.dp))

                // Displays the percentage of a promotion
                Box(
                    modifier = modifier_circularChips
                        .background(MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Text(
                        modifier = modifier_circularChips_text,
                        text = "Out of stock",
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                // Checks whether the product is low in stock
            } else if(isProductLowInStock(quantity)) {
                // Leaves a space between the chips
                Spacer(modifier = Modifier.width(4.dp))

                Box(
                    modifier = modifier_circularChips
                        .background(MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Text(
                        modifier = modifier_circularChips_text,
                        text = "Low in stock",
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Title of a product
        Text(
            style = TextStyle(
                lineHeight = 32.sp
            ),
            fontSize = MaterialTheme.typography.headlineLarge.fontSize,
            text = productName
        )

        Spacer(modifier = Modifier.height(4.dp))

        ProductPriceView(
            price = price,
            currentDate = currentDate,
            promotion = promotion
        )
    }
}

@Composable
fun ProductPriceView(
    price : Double,
    currentDate: LocalDate,
    promotion: Promotion?
) {
    val modifier_circularChips = Modifier
        //.padding(6.dp)
        .clip(CircleShape)
    val modifier_circularChips_text = Modifier
        .padding(6.dp)

    /* Checks whether there is a promotion for the product and
                whether the promotion has started and ended*/
    // Note: Remember to convert Java's 'LocalDate' to Kotlin's 'LocalDate'.
    if (promotion != null && isPromotionAvailable(
            currentDate,
            promotion.startDate.toJavaLocalDate(),
            promotion.endDate.toJavaLocalDate())
    ) {
        // To cause errors
        /*if((currentDate.isEqual(promotion.startDate) || currentDate.isAfter(promotion.startDate)) &&
        (currentDate.isBefore(promotion.endDate) || currentDate.isEqual(promotion.endDate))) {*/
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                //modifier = modifier_circularChips
            ) {
                // The original price of a promotion
                Text(
                    //modifier = modifier_circularChips_text,
                    fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                    textDecoration = TextDecoration.LineThrough,
                    /* Note: Use the following 'BigDecimal' to round up a double-precision value to N
                     *       decimal places.*/
                    text = "RM" + BigDecimal(price)
                        .setScale(2, RoundingMode.CEILING)
                        .toString()
                )
            }

            // Leaves a space between the chips
            Spacer(modifier = Modifier.width(4.dp))

            // Displays the percentage of a promotion
            Box(
                modifier = modifier_circularChips
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                Text(
                    modifier = modifier_circularChips_text,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    text = "-" + (promotion.discountPercentage * 100).toString() + "%"
                )
            }

            // Leaves a space between the chips
            Spacer(modifier = Modifier.width(4.dp))

            Box(
                //modifier = modifier_circularChips
            ) {
                // Description of a promotion
                Text(
                    //modifier = modifier_circularChips_text,
                    fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                    text = displayPrice(calculateDiscountedPrice(price, promotion.discountPercentage))/*"RM" + BigDecimal(price * (1 - promotion.discountPercentage))
                            .setScale(2, RoundingMode.CEILING)
                            .toString()*/
                )
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Box(
                //modifier = modifier_circularChips,
            ) {
                // The original price of a product
                Text(
                    //modifier = modifier_circularChips_text,
                    fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                    text = "RM" + BigDecimal(price)
                        .setScale(2, RoundingMode.CEILING)
                        .toString()
                )
            }
        }
    }
}

@Preview(name = "Product's brief details view - Light theme")
@Composable
fun Preview_ProductBriefDetailsView_LightTheme() {
    SingleVendorECommerceSystemTheme {
        ProductBriefDetailsView(
            productName = ChiliSauceA.product.productName,
            categoryName = ChiliSauce.category.categoryName,
            quantity = ChiliSauceA.product.quantity,
            price = ChiliSauceA.product.price,
            promotion = ChiliSauceA.promotion
        )
    }
}

@Preview(name = "Product's brief details view - Dark theme")
@Composable
fun Preview_ProductBriefDetailsView_DarkTheme() {
    SingleVendorECommerceSystemTheme(darkTheme = true) {
        ProductBriefDetailsView(
            productName = ChiliSauceA.product.productName,
            categoryName = ChiliSauce.category.categoryName,
            quantity = ChiliSauceA.product.quantity,
            price = ChiliSauceA.product.price,
            promotion = ChiliSauceA.promotion
        )
    }
}