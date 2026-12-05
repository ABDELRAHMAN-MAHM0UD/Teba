package com.example.debtmanager.presentation.screens

import android.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.debtmanager.domain.model.Expense
import com.example.debtmanager.presentation.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val allExpenses by viewModel.expenses.collectAsState()
    val expenseError by viewModel.expenseError.collectAsState()

    // حقول إضافة مصروف جديد
    var amountText by remember { mutableStateOf("") }
    var expenseType by remember { mutableStateOf("") }
    var selectedExpenseDateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showExpenseDatePicker by remember { mutableStateOf(false) }

    // فلتر بالشهر والسنة فقط
    val nowCal = remember { Calendar.getInstance() }
    val currentYear = nowCal.get(Calendar.YEAR)
    val currentMonth = nowCal.get(Calendar.MONTH) + 1

    var filterYear by remember { mutableIntStateOf(currentYear) }
    var filterMonth by remember { mutableIntStateOf(currentMonth) }

    var expenseToDelete by remember { mutableStateOf<Expense?>(null) }

    val dateFormatter = remember { SimpleDateFormat("yyyy/MM/dd", Locale("ar")) }

    LaunchedEffect(Unit) {
        viewModel.clearExpenseError()
    }

    if (showExpenseDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = selectedExpenseDateMillis)
        DatePickerDialog(
            onDismissRequest = { showExpenseDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { chosenDayStart ->
                            val chosenCal = Calendar.getInstance().apply { timeInMillis = chosenDayStart }
                            val nowTimeCal = Calendar.getInstance()
                            chosenCal.set(Calendar.HOUR_OF_DAY, nowTimeCal.get(Calendar.HOUR_OF_DAY))
                            chosenCal.set(Calendar.MINUTE, nowTimeCal.get(Calendar.MINUTE))
                            chosenCal.set(Calendar.SECOND, nowTimeCal.get(Calendar.SECOND))
                            selectedExpenseDateMillis = chosenCal.timeInMillis
                        }
                        showExpenseDatePicker = false
                    }
                ) {
                    Text("اختيار", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExpenseDatePicker = false }) {
                    Text("إلغاء")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    // مصاريف الشهر المحدد في السنة المحددة (من الأحدث للأقدم)
    val monthlyExpenses = remember(allExpenses, filterYear, filterMonth) {
        val cal = Calendar.getInstance()
        allExpenses
            .filter { item ->
                cal.timeInMillis = item.date
                val y = cal.get(Calendar.YEAR)
                val m = cal.get(Calendar.MONTH) + 1
                y == filterYear && m == filterMonth
            }
            .sortedByDescending { it.date }
    }

    // إجمالي مصاريف الشهر كامل
    val totalMonthAmount = remember(monthlyExpenses) {
        monthlyExpenses.sumOf { it.amount }
    }

    // إجمالي مصاريف السنة كاملة
    val totalYearAmount = remember(allExpenses, filterYear) {
        val cal = Calendar.getInstance()
        allExpenses
            .filter { item ->
                cal.timeInMillis = item.date
                cal.get(Calendar.YEAR) == filterYear
            }
            .sumOf { it.amount }
    }

    val yearOptions = remember(currentYear, filterYear) {
        val base = ((currentYear - 5)..currentYear).toList().reversed()
        if (filterYear !in base) (base + filterYear).sortedDescending() else base
    }
    val monthOptions = remember { (1..12).toList() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("المصروفات", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع"
                        )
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // كارت إضافة مصروف جديد
            item(key = "add_expense_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "إضافة مصروف جديد",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = it },
                            label = { Text("المبلغ المصروف *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = expenseType,
                            onValueChange = { expenseType = it },
                            label = { Text("نوع المصروف *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedButton(
                            onClick = { showExpenseDatePicker = true },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("التاريخ: ${dateFormatter.format(Date(selectedExpenseDateMillis))}",
                                style = TextStyle(
                                    fontWeight = FontWeight.W600,
                                    fontSize = 17.sp)
                                )
                        }

                        expenseError?.let { err ->
                            Text(
                                text = err,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // الحفظ إجراء رئيسي عادي (مش تحذير) فبياخد لون التطبيق الأساسي
                        Button(
                            onClick = {
                                val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
                                viewModel.addExpense(
                                    amount = parsedAmount,
                                    type = expenseType,
                                    date = selectedExpenseDateMillis
                                ) {
                                    amountText = ""
                                    expenseType = ""
                                    selectedExpenseDateMillis = System.currentTimeMillis()
                                }
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        ) {
                            Text(
                                "حفظ المصروف",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // أول السجل: فلتر بالشهر والسنة فقط
            item(key = "filter_month_year") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "عرض مصاريف الشهر والسنة",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    filterYear = currentYear
                                    filterMonth = currentMonth
                                }
                            ) {
                                Text("الشهر الحالي", fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ExpenseDropdownSelector(
                                label = "الشهر",
                                selectedValue = filterMonth,
                                options = monthOptions,
                                formatOption = { monthNameArabic(it) },
                                onSelect = { filterMonth = it },
                                modifier = Modifier.weight(1.3f)
                            )

                            ExpenseDropdownSelector(
                                label = "السنة",
                                selectedValue = filterYear,
                                options = yearOptions,
                                formatOption = { it.toString() },
                                onSelect = { filterYear = it },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item(key = "expenses_header") {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "مصاريف ${monthNameArabic(filterMonth)} $filterYear",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "اضغط مطولاً للحذف",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (monthlyExpenses.isEmpty()) {
                item(key = "empty_expenses") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "لا توجد مصروفات مسجلة في ${monthNameArabic(filterMonth)} $filterYear",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(monthlyExpenses, key = { it.id }) { expense ->
                    ExpenseRow(
                        expense = expense,
                        dateFormatter = dateFormatter,
                        onLongClick = { expenseToDelete = expense }
                    )
                }
            }

            // تحت السجل خالص: إجمالي مصاريف الشهر كامل ثم السنة كاملة
            item(key = "totals_footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "إجمالي مصاريف شهر ${monthNameArabic(filterMonth)} كامل",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp)
                            )
                            Text(
                                text = "$totalMonthAmount ج.م",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "إجمالي مصاريف سنة $filterYear كاملة",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp)
                            )
                            Text(
                                text = "$totalYearAmount ج.م",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }

        expenseToDelete?.let { target ->
            AlertDialog(
                onDismissRequest = { expenseToDelete = null },
                title = { Text("حذف المصروف", fontWeight = FontWeight.Bold) },
                text = {
                    Text("هل تريد حذف مصروف (${target.type}) بقيمة ${target.amount} ج.م؟")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val id = target.id
                            expenseToDelete = null
                            viewModel.deleteExpense(id)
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
                    TextButton(onClick = { expenseToDelete = null }) {
                        Text("إلغاء")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseDropdownSelector(
    label: String,
    selectedValue: Int,
    options: List<Int>,
    formatOption: (Int) -> String,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = formatOption(selectedValue),
            onValueChange = {},
            readOnly = true,
            label = { Text(label, maxLines = 1) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(formatOption(option)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExpenseRow(
    expense: Expense,
    dateFormatter: SimpleDateFormat,
    onLongClick: () -> Unit
) {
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.type,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = dateFormatter.format(Date(expense.date)),
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.W600,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "- ${expense.amount} ج.م",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
