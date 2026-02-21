package com.example.greenpay.data.model

data class Transaction(
    val id: String = "",
    val userId: String = "",
    val code: String = "",
    val points: Int = 0,
    val date: Long = System.currentTimeMillis(),
    val wasteType: String = ""
)