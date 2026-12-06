package com.example.debtmanager.domain.usecase

import com.example.debtmanager.domain.model.Client
import com.example.debtmanager.domain.model.Expense
import com.example.debtmanager.domain.model.Transaction
import com.example.debtmanager.domain.repository.DebtRepository
import kotlinx.coroutines.flow.Flow

/**
 * Domain operations exposed to the presentation layer.
 * Each operation delegates to the repository abstraction, keeping Firebase
 * and other data-source details outside the domain and presentation layers.
 */
class DebtUseCases(repository: DebtRepository) {
    val isUserLoggedIn = IsUserLoggedInUseCase(repository)
    val login = LoginUseCase(repository)
    val getClients = GetClientsUseCase(repository)
    val getClientById = GetClientByIdUseCase(repository)
    val getClientTransactions = GetClientTransactionsUseCase(repository)
    val getAllPaymentTransactions = GetAllPaymentTransactionsUseCase(repository)
    val getExpenses = GetExpensesUseCase(repository)
    val addClient = AddClientUseCase(repository)
    val updateClient = UpdateClientUseCase(repository)
    val deleteClient = DeleteClientUseCase(repository)
    val addTransaction = AddTransactionUseCase(repository)
    val deleteTransaction = DeleteTransactionUseCase(repository)
    val addExpense = AddExpenseUseCase(repository)
    val deleteExpense = DeleteExpenseUseCase(repository)
}

class IsUserLoggedInUseCase(private val repository: DebtRepository) {
    operator fun invoke(): Boolean = repository.isUserLoggedIn()
}

class LoginUseCase(private val repository: DebtRepository) {
    suspend operator fun invoke(phone: String, password: String): Result<Unit> =
        repository.login(phone, password)
}

class GetClientsUseCase(private val repository: DebtRepository) {
    operator fun invoke(): Flow<List<Client>> = repository.getClientsFlow()
}

class GetClientByIdUseCase(private val repository: DebtRepository) {
    operator fun invoke(clientId: String): Flow<Client?> = repository.getClientByIdFlow(clientId)
}

class GetClientTransactionsUseCase(private val repository: DebtRepository) {
    operator fun invoke(clientId: String): Flow<List<Transaction>> =
        repository.getClientTransactionsFlow(clientId)
}

class GetAllPaymentTransactionsUseCase(private val repository: DebtRepository) {
    operator fun invoke(): Flow<List<Transaction>> = repository.getAllPaymentTransactionsFlow()
}

class GetExpensesUseCase(private val repository: DebtRepository) {
    operator fun invoke(): Flow<List<Expense>> = repository.getExpensesFlow()
}

class AddClientUseCase(private val repository: DebtRepository) {
    suspend operator fun invoke(client: Client): Result<Unit> = repository.addClient(client)
}

class UpdateClientUseCase(private val repository: DebtRepository) {
    suspend operator fun invoke(client: Client): Result<Unit> = repository.updateClient(client)
}

class DeleteClientUseCase(private val repository: DebtRepository) {
    suspend operator fun invoke(clientId: String): Result<Unit> = repository.deleteClient(clientId)
}

class AddTransactionUseCase(private val repository: DebtRepository) {
    suspend operator fun invoke(transaction: Transaction): Result<Unit> =
        repository.addTransaction(transaction)
}

class DeleteTransactionUseCase(private val repository: DebtRepository) {
    suspend operator fun invoke(clientId: String, transactionId: String): Result<Unit> =
        repository.deleteTransaction(clientId, transactionId)
}

class AddExpenseUseCase(private val repository: DebtRepository) {
    suspend operator fun invoke(expense: Expense): Result<Unit> = repository.addExpense(expense)
}

class DeleteExpenseUseCase(private val repository: DebtRepository) {
    suspend operator fun invoke(expenseId: String): Result<Unit> = repository.deleteExpense(expenseId)
}
