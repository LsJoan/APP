package com.example.model

import com.squareup.moshi.JsonClass

/**
 * Representa un movimiento financiero de tipo ingreso o gasto.
 */
@JsonClass(generateAdapter = true)
data class Transaction(
    val id: String,
    val amount: Double,
    val isIncome: Boolean,
    val timestamp: Long,
    val note: String = ""
)
