package com.example.svecs.search.logic

import com.example.svecs.catalogue.logic.search.promotion.Product
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PromotionResult(
    val productId : Int,
    val discountPercentage : Double,
    /*
    * ERROR with 'Date':
    * Serializer was not found for type 'Date'. To use a context serializer as the fallback,
    * explicitly annotate type or property with '@Contextual'.*/
    @Contextual val startDate: LocalDate,  // Make sure the 'Date' is serialisable.
    @Contextual val endDate : LocalDate,
    // To cause errors
    /*@Contextual val startDate : java.time.LocalDate,
    @Contextual val endDate : java.time.LocalDate,*/
    @SerialName("Product")
    val product : Product
)
