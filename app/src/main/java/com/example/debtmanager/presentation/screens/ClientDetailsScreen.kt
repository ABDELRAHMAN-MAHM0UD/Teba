package com.example.debtmanager.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.debtmanager.domain.model.Transaction
import com.example.debtmanager.domain.model.TransactionType
import com.example.debtmanager.presentation.components.TransactionDialog
import com.example.debtmanager.presentation.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientDetailsScreen(
    clientId: String,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val client by viewModel.getClientDetails(clientId).collectAsState(initial = null)
    val transactions by viewModel.getClientTransactions(clientId).collectAsState(initial = emptyList())
    var activeDialogType by remember { mutableStateOf<TransactionType?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(client?.name ?: "تفاصيل العميل") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { padding ->
        client?.let { currentClient ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // بطاقة بيانات العميل وإجمالي المديونية
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = currentClient.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("الهاتف: ${currentClient.phone.ifBlank { "غير مسجل" }}")
                            Text("رقم الصفحة: ${currentClient.pageNumber ?: "غير مسجل"}")
                        }
                        if (currentClient.notes.isNotBlank()) {
                            Text(
                                text = "ملاحظات: ${currentClient.notes}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            text = "إجمالي المديونية: ${currentClient.totalDebt} ج.م",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                // زرارين: سداد و إضافة
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { activeDialogType = TransactionType.PAYMENT },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) {
                        Text("سداد", style = MaterialTheme.typography.titleMedium)
                    }

                    Button(
                        onClick = { activeDialogType = TransactionType.ADDITION },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                    ) {
                        Text("إضافة", style = MaterialTheme.typography.titleMedium)
                    }
                }

                // سجل العمليات
                Text(
                    text = "سجل العمليات",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(transactions, key = { it.id }) { tx ->
                        TransactionRow(tx)
                    }
                }
            }
        }

        activeDialogType?.let { type ->
            TransactionDialog(
                type = type,
                onDismiss = { activeDialogType = null },
                onConfirm = { amount, date, itemName ->
                    viewModel.recordTransaction(clientId, type, amount, date, itemName) {
                        activeDialogType = null
                    }
                }
            )
        }
    }
}

@Composable
fun TransactionRow(tx: Transaction) {
    val dateFormatter = remember { SimpleDateFormat("yyyy/MM/dd", Locale("ar")) }
    val isPayment = tx.type == TransactionType.PAYMENT

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (isPayment) "سداد نقدي" else "إضافة: ${tx.itemName}",
                    fontWeight = FontWeight.Bold,
                    color = if (isPayment) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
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