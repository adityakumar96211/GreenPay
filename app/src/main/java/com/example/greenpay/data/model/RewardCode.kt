package com.example.greenpay.data.model

data class RewardCode(
    val code: String = "",
    val points: Int = 0,
    val used: Boolean = false,
    val reservedBy: String? = null // For temporary reservation during simulation
)