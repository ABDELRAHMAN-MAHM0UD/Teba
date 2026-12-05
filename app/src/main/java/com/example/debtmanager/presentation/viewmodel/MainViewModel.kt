package com.example.debtmanager.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.debtmanager.domain.model.Client
import com.example.debtmanager.domain.model.Expense
import com.example.debtmanager.domain.model.Transaction
import com.example.debtmanager.domain.model.TransactionType
import com.example.debtmanager.domain.repository.DebtRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: DebtRepository
) : ViewModel() {

    private val _hasSavedSession = MutableStateFlow(repository.isUserLoggedIn())
    val hasSavedSession: StateFlow<Boolean> = _hasSavedSession.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _transactionError = MutableStateFlow<String?>(null)
    val transactionError: StateFlow<String?> = _transactionError.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val allPayments: StateFlow<List<Transaction>> = repository
        .getAllPaymentTransactionsFlow()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredClients: StateFlow<List<Client>> = combine(
        repository.getClientsFlow().catch { emit(emptyList()) },
        _searchQuery
    ) { clients, query ->
        val searched = if (query.isBlank()) {
            clients
        } else {
            val cleanQuery = query.trim().lowercase()
            clients.filter {
                it.name.lowercase().contains(cleanQuery) ||
                        it.phone.contains(cleanQuery)
            }
        }

        searched.sortedWith(
            compareBy<Client> { it.pageNumber == null }
                .thenBy { it.pageNumber ?: Int.MAX_VALUE }
                .thenBy { it.name.lowercase() }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // أضف هذه الخصائص والدوال داخل MainViewModel

    private val _expenseError = MutableStateFlow<String?>(null)
    val expenseError: StateFlow<String?> = _expenseError.asStateFlow()

    val expenses: StateFlow<List<Expense>> = repository
        .getExpensesFlow()
        .map { list -> list.sortedByDescending { it.date } }
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun clearExpenseError() {
        _expenseError.value = null
    }

    fun addExpense(amount: Double, type: String, date: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _expenseError.value = null
            val cleanType = type.trim()
            if (amount <= 0.0) {
                _expenseError.value = "يرجى إدخال مبلغ صحيح أكبر من صفر"
                return@launch
            }
            if (cleanType.isBlank()) {
                _expenseError.value = "يرجى إدخال نوع المصروف"
                return@launch
            }

            val expense = Expense(
                amount = amount,
                type = cleanType,
                date = date
            )
            repository.addExpense(expense)
                .onSuccess { onSuccess() }
                .onFailure { err ->
                    _expenseError.value = err.message ?: "تعذر حفظ المصروف"
                }
        }
    }

    fun deleteExpense(expenseId: String) {
        viewModelScope.launch {
            _expenseError.value = null
            repository.deleteExpense(expenseId)
                .onFailure { err ->
                    _expenseError.value = err.message ?: "تعذر حذف المصروف"
                }
        }
    }
    fun onBiometricSuccess() {
        _isAuthenticated.value = true
    }

    fun login(phone: String, password: String) {
        viewModelScope.launch {
            if (phone.isBlank() || password.isBlank()) {
                _loginError.value = "يرجى إدخال رقم الهاتف وكلمة المرور"
                return@launch
            }
            _isLoading.value = true
            _loginError.value = null
            repository.login(phone.trim(), password)
                .onSuccess {
                    _hasSavedSession.value = true
                    _isAuthenticated.value = true
                }
                .onFailure {
                    _loginError.value = "فشل تسجيل الدخول: تأكد من رقم الهاتف وكلمة المرور"
                }
            _isLoading.value = false
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addNewClient(
        name: String,
        initialDebt: Double,
        pageNumber: Int?,
        phone: String,
        notes: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val client = Client(
                name = name.trim(),
                totalDebt = initialDebt.coerceAtLeast(0.0),
                pageNumber = pageNumber,
                phone = phone.trim(),
                notes = notes.trim().take(120)
            )
            repository.addClient(client).onSuccess { onSuccess() }
        }
    }

    fun updateClient(
        currentClient: Client,
        name: String,
        totalDebt: Double,
        pageNumber: Int?,
        phone: String,
        notes: String = currentClient.notes,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _transactionError.value = null
            val cleanName = name.trim()
            if (cleanName.isBlank()) {
                _transactionError.value = "اسم العميل لا يمكن أن يكون فارغاً"
                return@launch
            }
            if (totalDebt < 0.0) {
                _transactionError.value = "الرصيد الإجمالي لا يمكن أن يكون بالسالب"
                return@launch
            }

            val updated = currentClient.copy(
                name = cleanName,
                totalDebt = totalDebt,
                pageNumber = pageNumber,
                phone = phone.trim(),
                notes = notes.trim().take(120)
            )
            repository.updateClient(updated)
                .onSuccess { onSuccess() }
                .onFailure { err ->
                    _transactionError.value = err.message ?: "تعذر حفظ التعديلات"
                }
        }
    }

    fun deleteClient(clientId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.deleteClient(clientId).onSuccess { onSuccess() }
        }
    }

    fun getClientDetails(clientId: String): Flow<Client?> = repository.getClientByIdFlow(clientId)

    fun getClientTransactions(clientId: String): Flow<List<Transaction>> =
        repository.getClientTransactionsFlow(clientId)
            .map { list ->
                list.sortedByDescending { it.date }
            }

    fun clearTransactionError() {
        _transactionError.value = null
    }

    fun recordTransaction(
        clientId: String,
        type: TransactionType,
        amount: Double,
        date: Long,
        itemName: String = "",
        notes: String = "",
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _transactionError.value = null
            val tx = Transaction(
                clientId = clientId,
                type = type,
                amount = amount,
                date = date,
                itemName = itemName.trim(),
                notes = notes.trim()
            )
            repository.addTransaction(tx)
                .onSuccess { onSuccess() }
                .onFailure { err ->
                    _transactionError.value = err.message ?: "تعذر إتمام العملية"
                }
        }
    }
    fun deleteTransaction(clientId: String, transactionId: String) {
        viewModelScope.launch {
            _transactionError.value = null
            repository.deleteTransaction(clientId, transactionId)
                .onFailure { err ->
                    _transactionError.value = err.message ?: "تعذر حذف العملية"
                }
        }
    }
}