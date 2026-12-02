package com.example.debtmanager.domain.repository

import com.example.debtmanager.domain.model.Client
import com.example.debtmanager.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface DebtRepository {
    fun isUserLoggedIn(): Boolean
    suspend fun login(phone: String, password: String): Result<Unit> // تم التعديل لـ String
    fun getClientsFlow(): Flow<List<Client>>
    fun getClientByIdFlow(clientId: String): Flow<Client?>
    fun getClientTransactionsFlow(clientId: String): Flow<List<Transaction>>
    suspend fun addClient(client: Client): Result<Unit>
    suspend fun addTransaction(transaction: Transaction): Result<Unit>
}