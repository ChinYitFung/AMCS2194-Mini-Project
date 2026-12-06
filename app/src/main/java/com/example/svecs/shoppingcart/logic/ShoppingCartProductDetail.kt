package com.example.svecs.shoppingcart.logic

import com.example.svecs.category.model.Category
import com.example.svecs.productimage.model.ProductImage
import com.example.svecs.promotion.model.Promotion
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("Product")
data class ShoppingCartProductDetail(
    val productId : Int,
    val productName : String,
    @SerialName("Category")
    val category : Category,
    val quantity : Int,
    val price : Double,
    @SerialName("ProductImage")
    val productImage: ProductImage?,
    @SerialName("Promotion")
    val promotion: Promotion?
)