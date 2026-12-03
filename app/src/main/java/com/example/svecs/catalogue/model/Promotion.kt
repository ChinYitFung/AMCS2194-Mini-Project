package com.example.svecs.catalogue.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

@Serializable
data class Promotion(
    val productId : Int,
    val discountPercentage : Double,
    /*
    * ERROR with 'Date':
    * Serializer was not found for type 'Date'. To use a context serializer as the fallback,
    * explicitly annotate type or property with '@Contextual'.*/
    @Contextual val startDate: LocalDate,  // Make sure the 'Date' is serialisable.
    @Contextual val endDate : LocalDate
)
