package com.example.fintrack

import java.util.Date

data class Transaction(
    val id: Long = System.currentTimeMillis(),
    val amount: Double,
    val type: String, // "income" or "expense"
    val category: String,
    val description: String,
    val date: Date = Date(),
    val paymentMethod: String
)

data class Budget(
    val category: String,
    val limit: Double
)

data class SavingGoal(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val target: Double,
    var current: Double
)