package com.example.greenpay.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val points: Int = 0,
    val totalDeposits: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)