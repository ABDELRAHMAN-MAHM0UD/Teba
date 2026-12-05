package com.example.debtmanager.presentation.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.debtmanager.domain.model.Client
import com.example.debtmanager.domain.model.Transaction
import com.example.debtmanager.domain.model.TransactionType
import com.example.debtmanager.presentation.components.TransactionDialog
import com.example.debtmanager.presentation.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

private enum class EditableClientField {
    NAME, TOTAL_DEBT, PHONE, PAGE_NUMBER, NOTES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientDetailsScreen(
    clientId: String,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val client by viewModel.getClientDetails(clientId).collectAsState(initial = null)
    val transactions by viewModel.getClientTransactions(clientId).collectAsState(initial = emptyList())
    val transactionError by viewModel.transactionError.collectAsState()

    var activeDialogType by remember { mutableStateOf<TransactionType?>(null) }
    var showDeleteClientConfirm by remember { mutableStateOf(false) }
    var transactionToDelete by remember { mutableStateOf<Transaction?>(null) }

    // حالة التعديل المباشر للحقول
    var editingField by remember { mutableStateOf<EditableClientField?>(null) }
    var draftText by remember { mutableStateOf("") }

    fun startEditing(field: EditableClientField, currentClient: Client) {
        viewModel.clearTransactionError()
        editingField = field
        draftText = when (field) {
            EditableClientField.NAME -> currentClient.name
            EditableClientField.TOTAL_DEBT -> currentClient.totalDebt.toString()
            EditableClientField.PHONE -> currentClient.phone
            EditableClientField.PAGE_NUMBER -> currentClient.pageNumber?.toString() ?: ""
            EditableClientField.NOTES -> currentClient.notes ?: ""
        }
    }

    fun commitEditing(currentClient: Client) {
        val field = editingField ?: return
        when (field) {
            EditableClientField.NAME -> {
                viewModel.updateClient(
                    currentClient = currentClient,
                    name = draftText,
                    totalDebt = currentClient.totalDebt,
                    pageNumber = currentClient.pageNumber,
                    phone = currentClient.phone,
                    notes = currentClient.notes ?: ""
                ) { editingField = null }
            }
            EditableClientField.TOTAL_DEBT -> {
                val parsedDebt = draftText.toDoubleOrNull()
                if (parsedDebt == null) {
                    return
                }
                viewModel.updateClient(
                    currentClient = currentClient,
                    name = currentClient.name,
                    totalDebt = parsedDebt,
                    pageNumber = currentClient.pageNumber,
                    phone = currentClient.phone,
                    notes = currentClient.notes ?: ""
                ) { editingField = null }
            }
            EditableClientField.PHONE -> {
                viewModel.updateClient(
                    currentClient = currentClient,
                    name = currentClient.name,
                    totalDebt = currentClient.totalDebt,
                    pageNumber = currentClient.pageNumber,
                    phone = draftText,
                    notes = currentClient.notes ?: ""
                ) { editingField = null }
            }
            EditableClientField.PAGE_NUMBER -> {
                val parsedPage = if (draftText.isBlank()) null else draftText.toIntOrNull()
                viewModel.updateClient(
                    currentClient = currentClient,
                    name = currentClient.name,
                    totalDebt = currentClient.totalDebt,
                    pageNumber = parsedPage,
                    phone = currentClient.phone,
                    notes = currentClient.notes ?: ""
                ) { editingField = null }
            }
            EditableClientField.NOTES -> {
                viewModel.updateClient(
                    currentClient = currentClient,
                    name = currentClient.name,
                    totalDebt = currentClient.totalDebt,
                    pageNumber = currentClient.pageNumber,
                    phone = currentClient.phone,
                    notes = draftText
                ) { editingField = null }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.clearTransactionError()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(client?.name ?: "تفاصيل العميل") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                actions = {
                    if (client != null) {
                        IconButton(onClick = { showDeleteClientConfirm = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "مسح العميل",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        client?.let { currentClient ->
            val currentNotes = currentClient.notes?.trim().orEmpty()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1) الاسم (قابل للتعديل بالضغط)
                        if (editingField == EditableClientField.NAME) {
                            InlineEditableField(
                                value = draftText,
                                onValueChange = { draftText = it },
                                label = "اسم العميل",
                                keyboardType = KeyboardType.Text,
                                onSave = { commitEditing(currentClient) },
                                onCancel = { editingField = null }
                            )
                        } else {
                            Text(
                                text = currentClient.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { startEditing(EditableClientField.NAME, currentClient) }
                            )
                        }

                        // 2) رقم التليفون و 3) رقم الصفحة (كل منهما قابل للتعديل بالضغط)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                if (editingField == EditableClientField.PHONE) {
                                    InlineEditableField(
                                        value = draftText,
                                        onValueChange = { draftText = it },
                                        label = "رقم التليفون",
                                        keyboardType = KeyboardType.Phone,
                                        onSave = { commitEditing(currentClient) },
                                        onCancel = { editingField = null }
                                    )
                                } else {
                                    Text(
                                        text = "الهاتف: ${currentClient.phone.ifBlank { "غير مسجل" }}",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                startEditing(EditableClientField.PHONE, currentClient)
                                            }
                                    )
                                }
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                if (editingField == EditableClientField.PAGE_NUMBER) {
                                    InlineEditableField(
                                        value = draftText,
                                        onValueChange = { input ->
                                            if (input.length <= 6 && input.all { it.isDigit() }) {
                                                draftText = input
                                            }
                                        },
                                        label = "رقم الصفحة",
                                        keyboardType = KeyboardType.Number,
                                        onSave = { commitEditing(currentClient) },
                                        onCancel = { editingField = null }
                                    )
                                } else {
                                    Text(
                                        text = "الصفحة: ${currentClient.pageNumber ?: "غير مسجل"}",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                startEditing(EditableClientField.PAGE_NUMBER, currentClient)
                                            }
                                    )
                                }
                            }
                        }

                        // 4) الملاحظات (ظاهرة دائماً في مكانها وقابلة للإضافة أو التعديل بالضغط)
                        if (editingField == EditableClientField.NOTES) {
                            InlineEditableField(
                                value = draftText,
                                onValueChange = { input ->
                                    if (input.length <= 120) {
                                        draftText = input
                                    }
                                },
                                label = "ملاحظات",
                                keyboardType = KeyboardType.Text,
                                onSave = { commitEditing(currentClient) },
                                onCancel = { editingField = null }
                            )
                        } else {
                            Text(
                                text = if (currentNotes.isBlank()) {
                                    "ملاحظات: "
                                } else {
                                    "ملاحظات: $currentNotes"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        startEditing(EditableClientField.NOTES, currentClient)
                                    }
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        // 5) الرصيد الإجمالي / إجمالي المديونية (قابل للتعديل بالضغط)
                        if (editingField == EditableClientField.TOTAL_DEBT) {
                            InlineEditableField(
                                value = draftText,
                                onValueChange = { draftText = it },
                                label = "إجمالي المديونية",
                                keyboardType = KeyboardType.Decimal,
                                onSave = { commitEditing(currentClient) },
                                onCancel = { editingField = null }
                            )
                        } else {
                            Text(
                                text = "إجمالي المديونية: ${currentClient.totalDebt} ج.م",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        startEditing(EditableClientField.TOTAL_DEBT, currentClient)
                                    }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.clearTransactionError()
                            activeDialogType = TransactionType.PAYMENT
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) {
                        Text("سداد", style = MaterialTheme.typography.titleMedium)
                    }

                    Button(
                        onClick = {
                            viewModel.clearTransactionError()
                            activeDialogType = TransactionType.ADDITION
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                    ) {
                        Text("إضافة", style = MaterialTheme.typography.titleMedium)
                    }
                }

                transactionError?.let { errorMsg ->
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "سجل العمليات (اضغط مطولاً على عملية لحذفها)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(transactions, key = { it.id }) { tx ->
                        TransactionRow(
                            tx = tx,
                            onLongClick = { transactionToDelete = tx }
                        )
                    }
                }
            }
        }

        if (showDeleteClientConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteClientConfirm = false },
                title = { Text("مسح العميل") },
                text = {
                    Text("هل أنت متأكد من مسح العميل (${client?.name ?: ""}) وجميع عملياته نهائياً؟")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteClientConfirm = false
                            viewModel.deleteClient(clientId) {
                                onBack()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("مسح")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteClientConfirm = false }) {
                        Text("إلغاء")
                    }
                }
            )
        }

        transactionToDelete?.let { tx ->
            val txLabel = if (tx.type == TransactionType.PAYMENT) {
                "عملية سداد بقيمة ${tx.amount} ج.م"
            } else {
                "عملية إضافة (${tx.itemName}) بقيمة ${tx.amount} ج.م"
            }

            AlertDialog(
                onDismissRequest = { transactionToDelete = null },
                title = { Text("حذف العملية") },
                text = {
                    Text("هل تريد حذف $txLabel وتحديث إجمالي المديونية تلقائياً؟")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val targetId = tx.id
                            transactionToDelete = null
                            viewModel.deleteTransaction(clientId, targetId)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("حذف")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { transactionToDelete = null }) {
                        Text("إلغاء")
                    }
                }
            )
        }

        activeDialogType?.let { type ->
            TransactionDialog(
                type = type,
                errorMessage = transactionError,
                onDismiss = {
                    viewModel.clearTransactionError()
                    activeDialogType = null
                },
                onConfirm = { amount, date, itemName, notes ->
                    viewModel.recordTransaction(clientId, type, amount, date, itemName, notes) {
                        activeDialogType = null
                    }
                }
            )
        }
    }
}

@Composable
private fun InlineEditableField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { onSave() }),
        trailingIcon = {
            Row {
                IconButton(onClick = onSave) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "حفظ",
                        tint = Color(0xFF2E7D32)
                    )
                }
                IconButton(onClick = onCancel) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "إلغاء"
                    )
                }
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TransactionRow(
    tx: Transaction,
    onLongClick: () -> Unit
) {
    val dateFormatter = remember { SimpleDateFormat("yyyy/MM/dd", Locale("ar")) }
    val isPayment = tx.type == TransactionType.PAYMENT

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {},
                onLongClick = onLongClick
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isPayment) "سداد نقدي" else "إضافة: ${tx.itemName}",
                    fontWeight = FontWeight.Bold,
                    color = if (isPayment) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
                if (isPayment && tx.notes.isNotBlank()) {
                    Text(
                        text = "ملاحظة: ${tx.notes}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    text = dateFormatter.format(Date(tx.date)),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                text = "${if (isPayment) "-" else "+"} ${tx.amount} ج.م",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isPayment) Color(0xFF2E7D32) else Color(0xFFC62828)
            )
        }
    }
}