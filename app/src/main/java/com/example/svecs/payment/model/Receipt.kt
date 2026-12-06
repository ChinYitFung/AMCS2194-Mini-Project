package com.example.svecs.payment.model

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class Receipt(
    val receiptId: Int,
    val subtotal: Double,
    val salesServiceTax: Double,
    val grandTotal: Double,
    val paymentDateTime: String,
    val paymentStatus: String,
    val administratorRemarks: String? = null
)