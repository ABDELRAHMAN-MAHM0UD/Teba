package com.example.debtmanager.presentation.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                title = { Text(client?.name ?: "تفاصيل العميل", fontWeight = FontWeight.Bold) },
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
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { padding ->
        client?.let { currentClient ->
            val currentNotes = currentClient.notes?.trim().orEmpty()

            // كل المحتوى داخل قائمة واحدة قابلة للتمرير عشان السجل ياخد المساحة الكاملة حتى على الشاشات الصغيرة
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "client_header") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                EditableText(
                                    text = currentClient.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    onClick = { startEditing(EditableClientField.NAME, currentClient) }
                                )
                            }

                            // 2) رقم التليفون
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
                                EditableText(
                                    text = "الهاتف: ${currentClient.phone.ifBlank { "غير مسجل" }}",
                                    onClick = { startEditing(EditableClientField.PHONE, currentClient) }
                                )
                            }

                            // 3) رقم الصفحة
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
                                EditableText(
                                    text = "الصفحة: ${currentClient.pageNumber ?: "غير مسجل"}",
                                    onClick = { startEditing(EditableClientField.PAGE_NUMBER, currentClient) }
                                )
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
                                EditableText(
                                    text = if (currentNotes.isBlank()) {
                                        "ملاحظات: لا توجد"
                                    } else {
                                        "ملاحظات: $currentNotes"
                                    },
                                    onClick = { startEditing(EditableClientField.NOTES, currentClient) }
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 6.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )

                            // 5) إجمالي المديونية (قابل للتعديل بالضغط) داخل خانة حمراء هادئة
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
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
                                        EditableText(
                                            text = "إجمالي المديونية: ${currentClient.totalDebt} ج.م",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            iconTint = MaterialTheme.colorScheme.onErrorContainer,
                                            onClick = {
                                                startEditing(EditableClientField.TOTAL_DEBT, currentClient)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "action_buttons") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.clearTransactionError()
                                activeDialogType = TransactionType.PAYMENT
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary
                            )
                        ) {
                            Text("سداد", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                viewModel.clearTransactionError()
                                activeDialogType = TransactionType.ADDITION
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            )
                        ) {
                            Text("إضافة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                transactionError?.let { errorMsg ->
                    item(key = "transaction_error") {
                        Text(
                            text = errorMsg,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                item(key = "transactions_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "سجل العمليات",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "اضغط مطولاً على عملية لحذفها",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(transactions, key = { it.id }) { tx ->
                    TransactionRow(
                        tx = tx,
                        onLongClick = { transactionToDelete = tx }
                    )
                }
            }
        }

        if (showDeleteClientConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteClientConfirm = false },
                title = { Text("مسح العميل", fontWeight = FontWeight.Bold) },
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
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text("مسح", fontWeight = FontWeight.Bold)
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
                title = { Text("حذف العملية", fontWeight = FontWeight.Bold) },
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
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text("حذف", fontWeight = FontWeight.Bold)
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

/**
 * نص قابل للتعديل بالضغط، مع أيقونة قلم ظاهرة عشان يبان إنه قابل للتعديل.
 */
@Composable
private fun EditableText(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    fontWeight: FontWeight? = null,
    color: Color = Color.Unspecified,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = style,
            fontWeight = fontWeight,
            color = color,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = "تعديل",
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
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
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface
        ),
        trailingIcon = {
            Row {
                IconButton(onClick = onSave) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "حفظ",
                        tint = MaterialTheme.colorScheme.tertiary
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
    val accent = if (isPayment) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {},
                onLongClick = onLongClick
            ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Text(
                    text = if (isPayment) "سداد نقدي" else "إضافة: ${tx.itemName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                if (isPayment && tx.notes.isNotBlank()) {
                    Text(
                        text = "ملاحظة: ${tx.notes}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Text(
                    text = dateFormatter.format(Date(tx.date)),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.W600,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${if (isPayment) "-" else "+"} ${tx.amount} ج.م",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
        }
    }
}
