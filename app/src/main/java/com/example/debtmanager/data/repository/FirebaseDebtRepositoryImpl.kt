package com.example.debtmanager.data.repository

import com.example.debtmanager.domain.model.Client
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

    // تحويل رقم الهاتف لصيغة بريد إلكتروني صالحة لـ Firebase Auth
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

    override suspend fun addTransaction(transaction: Transaction): Result<Unit> {
        return try {
            val clientDoc = userClientsCollection().document(transaction.clientId)
            val txDoc = clientDoc.collection("transactions").document()
            val finalTx = transaction.copy(id = txDoc.id)

            firestore.runTransaction { dbTx ->
                val snapshot = dbTx.get(clientDoc)
                val currentDebt = snapshot.getDouble("totalDebt") ?: 0.0
                val newDebt = when (transaction.type) {
                    TransactionType.ADDITION -> currentDebt + transaction.amount
                    TransactionType.PAYMENT -> currentDebt - transaction.amount
                }
                dbTx.update(clientDoc, "totalDebt", newDebt)
                dbTx.set(txDoc, finalTx)
            }.await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}