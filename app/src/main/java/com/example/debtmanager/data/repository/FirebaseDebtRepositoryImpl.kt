package com.example.debtmanager.data.repository

import com.example.debtmanager.domain.model.Client
import com.example.debtmanager.domain.model.Expense
import com.example.debtmanager.domain.model.Transaction
import com.example.debtmanager.domain.model.TransactionType
import com.example.debtmanager.domain.repository.DebtRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseDebtRepositoryImpl(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : DebtRepository {

    private fun userClientsCollection() = auth.currentUser?.uid?.let { uid ->
        firestore.collection("users").document(uid).collection("clients")
    } ?: throw IllegalStateException("المستخدم غير مسجل الدخول")

    override fun isUserLoggedIn(): Boolean = auth.currentUser != null

    private fun phoneToEmail(phone: String): String {
        val cleanPhone = phone.trim().replace(" ", "")
        return "$cleanPhone@debtmanager.local"
    }

    override suspend fun login(phone: String, password: String): Result<Unit> {
        return try {
            val mappedEmail = phoneToEmail(phone)
            auth.signInWithEmailAndPassword(mappedEmail, password).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getClientsFlow(): Flow<List<Client>> = callbackFlow {
        val listener = userClientsCollection()
            .orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val clients = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Client::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(clients)
            }
        awaitClose { listener.remove() }
    }

    override fun getClientByIdFlow(clientId: String): Flow<Client?> = callbackFlow {
        val listener = userClientsCollection().document(clientId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val client = snapshot?.toObject(Client::class.java)?.copy(id = snapshot.id)
                trySend(client)
            }
        awaitClose { listener.remove() }
    }

    override fun getClientTransactionsFlow(clientId: String): Flow<List<Transaction>> = callbackFlow {
        val listener = userClientsCollection().document(clientId)
            .collection("transactions")
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Transaction::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun addClient(client: Client): Result<Unit> {
        return try {
            val docRef = userClientsCollection().document()
            val newClient = client.copy(id = docRef.id)
            docRef.set(newClient).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateClient(client: Client): Result<Unit> {
        return try {
            val clientDoc = userClientsCollection().document(client.id)
            val updates = mapOf(
                "name" to client.name,
                "totalDebt" to client.totalDebt,
                "pageNumber" to client.pageNumber,
                "phone" to client.phone,
                "notes" to (client.notes ?: "").take(120)
            )
            clientDoc.update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteClient(clientId: String): Result<Unit> {
        return try {
            val clientDoc = userClientsCollection().document(clientId)
            val txSnapshot = clientDoc.collection("transactions").get().await()

            val batch = firestore.batch()
            txSnapshot.documents.forEach { doc ->
                batch.delete(doc.reference)
            }
            batch.delete(clientDoc)
            batch.commit().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addTransaction(transaction: Transaction): Result<Unit> {
        return try {
            val clientDoc = userClientsCollection().document(transaction.clientId)
            val txDoc = clientDoc.collection("transactions").document()
            val finalTx = transaction.copy(id = txDoc.id)

            firestore.runTransaction { dbTx ->
                val snapshot = dbTx.get(clientDoc)
                val currentDebt = snapshot.getDouble("totalDebt") ?: 0.0

                if (transaction.type == TransactionType.PAYMENT && transaction.amount > currentDebt) {
                    throw IllegalStateException("المبلغ المسدد أكبر من قيمة الدين كاملة")
                }

                val newDebt = when (transaction.type) {
                    TransactionType.ADDITION -> currentDebt + transaction.amount
                    TransactionType.PAYMENT -> (currentDebt - transaction.amount).coerceAtLeast(0.0)
                }
                dbTx.update(clientDoc, "totalDebt", newDebt)
                dbTx.set(txDoc, finalTx)
            }.await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteTransaction(clientId: String, transactionId: String): Result<Unit> {
        return try {
            val clientDoc = userClientsCollection().document(clientId)
            val txDoc = clientDoc.collection("transactions").document(transactionId)

            firestore.runTransaction { dbTx ->
                val clientSnapshot = dbTx.get(clientDoc)
                val txSnapshot = dbTx.get(txDoc)

                val currentDebt = clientSnapshot.getDouble("totalDebt") ?: 0.0
                val tx = txSnapshot.toObject(Transaction::class.java)
                    ?: throw IllegalStateException("العملية غير موجودة")

                val updatedDebt = when (tx.type) {
                    TransactionType.ADDITION -> {
                        val candidate = currentDebt - tx.amount
                        if (candidate < 0.0) {
                            throw IllegalStateException("لا يمكن حذف العملية لأن المديونية ستصبح بالسالب")
                        }
                        candidate
                    }
                    TransactionType.PAYMENT -> currentDebt + tx.amount
                }

                dbTx.update(clientDoc, "totalDebt", updatedDebt)
                dbTx.delete(txDoc)
            }.await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getAllPaymentTransactionsFlow(): Flow<List<Transaction>> = callbackFlow {
        val clientsCol = userClientsCollection()
        val txListeners = mutableMapOf<String, com.google.firebase.firestore.ListenerRegistration>()
        val paymentsByClient = mutableMapOf<String, List<Transaction>>()

        fun emitCombinedPayments() {
            val allPayments = paymentsByClient.values.flatten()
                .sortedByDescending { it.date }
            trySend(allPayments)
        }

        val clientsListener = clientsCol.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val currentIds = snapshot?.documents?.map { it.id }?.toSet() ?: emptySet()

            // إزالة المستمعات للعملاء الذين تم حذفهم
            val removedIds = txListeners.keys - currentIds
            removedIds.forEach { removedId ->
                txListeners.remove(removedId)?.remove()
                paymentsByClient.remove(removedId)
            }
            if (removedIds.isNotEmpty()) {
                emitCombinedPayments()
            }

            // إضافة مستمع جديد لأي عميل جديد
            currentIds.forEach { clientId ->
                if (!txListeners.containsKey(clientId)) {
                    val reg = clientsCol.document(clientId)
                        .collection("transactions")
                        .addSnapshotListener { txSnapshot, txError ->
                            if (txError != null) return@addSnapshotListener
                            val payments = txSnapshot?.documents?.mapNotNull { doc ->
                                doc.toObject(Transaction::class.java)?.copy(id = doc.id)
                            }?.filter { it.type == TransactionType.PAYMENT } ?: emptyList()

                            paymentsByClient[clientId] = payments
                            emitCombinedPayments()
                        }
                    txListeners[clientId] = reg
                }
            }
        }

        awaitClose {
            clientsListener.remove()
            txListeners.values.forEach { it.remove() }
            txListeners.clear()
        }
    }

    // أضف هذه الدوال داخل FirebaseDebtRepositoryImpl

    private fun userExpensesCollection() = auth.currentUser?.uid?.let { uid ->
        firestore.collection("users").document(uid).collection("expenses")
    } ?: throw IllegalStateException("المستخدم غير مسجل الدخول")

    override fun getExpensesFlow(): Flow<List<Expense>> = callbackFlow {
        val listener = userExpensesCollection()
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Expense::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun addExpense(expense: Expense): Result<Unit> {
        return try {
            val docRef = userExpensesCollection().document()
            val finalExpense = expense.copy(id = docRef.id)
            docRef.set(finalExpense).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteExpense(expenseId: String): Result<Unit> {
        return try {
            userExpensesCollection().document(expenseId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}