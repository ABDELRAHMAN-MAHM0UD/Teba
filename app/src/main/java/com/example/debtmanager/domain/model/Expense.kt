package com.example.debtmanager.domain.model

data class Expense(
    val id: String = "",
    val amount: Double = 0.0,
    val type: String = "",
    val date: Long = System.currentTimeMillis()
)