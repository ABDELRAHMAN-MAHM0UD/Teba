package com.example.debtmanager.domain.model

enum class TransactionType {
    PAYMENT, // سداد (خصم)
    ADDITION // إضافة (زيادة مديونية)
}

data class Transaction(
    val id: String = "",
    val clientId: String = "",
    val type: TransactionType = TransactionType.ADDITION,
    val amount: Double = 0.0,
    val itemName: String = "", // اسم السلعة في حالة الإضافة
    val notes: String = "", // ملاحظات اختيارية (خاصة بالسداد)
    val date: Long = System.currentTimeMillis()
)