package com.example.svecs.product.logic

import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("Promotion")
data class FormPromotion(
    val productId : Int,
    val discountPercentage : Double,
    val startDate: LocalDate,
    val endDate : LocalDate
)
