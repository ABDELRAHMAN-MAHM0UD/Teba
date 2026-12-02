package com.example.debtmanager.domain.model

data class Client(
    val id: String = "",
    val name: String = "",
    val totalDebt: Double = 0.0,
    val pageNumber: Int? = null, // 4 أرقام اختياري
    val phone: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)