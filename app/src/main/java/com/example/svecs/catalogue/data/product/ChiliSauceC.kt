package com.example.svecs.catalogue.data.product

import com.example.svecs.product.model.Product
import com.example.svecs.productimage.model.ProductImage

object ChiliSauceC {
    val product = Product(
        productId = 3,
        productName = "Chili Sauce C",
        productDescription = "",
        quantity = 0,
        price = 20.00
    )
    val productImage = ProductImage(
        productId = product.productId,
        imageBytes = "\\"   // An illegal base64 string
    )
}