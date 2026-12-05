package com.example.debtmanager.domain.repository

import com.example.debtmanager.domain.model.Client
import com.example.debtmanager.domain.model.Expense
import com.example.debtmanager.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface DebtRepository {
    fun isUserLoggedIn(): Boolean
    suspend fun login(phone: String, password: String): Result<Unit>
    fun getClientsFlow(): Flow<List<Client>>
    fun getClientByIdFlow(clientId: String): Flow<Client?>
    fun getClientTransactionsFlow(clientId: String): Flow<List<Transaction>>
    fun getAllPaymentTransactionsFlow(): Flow<List<Transaction>>
    fun getExpensesFlow(): Flow<List<Expense>>
    suspend fun addClient(client: Client): Result<Unit>
    suspend fun updateClient(client: Client): Result<Unit>
    suspend fun deleteClient(clientId: String): Result<Unit>
    suspend fun addTransaction(transaction: Transaction): Result<Unit>
    suspend fun deleteTransaction(clientId: String, transactionId: String): Result<Unit>
    suspend fun addExpense(expense: Expense): Result<Unit>
    suspend fun deleteExpense(expenseId: String): Result<Unit>
}