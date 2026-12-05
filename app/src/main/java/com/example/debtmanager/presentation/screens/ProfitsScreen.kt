package com.example.debtmanager.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.debtmanager.domain.model.Expense
import com.example.debtmanager.domain.model.Transaction
import com.example.debtmanager.presentation.viewmodel.MainViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfitsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val payments by viewModel.allPayments.collectAsState()
    val expenses by viewModel.expenses.collectAsState()

    val nowCal = remember { Calendar.getInstance() }
    val currentYear = nowCal.get(Calendar.YEAR)
    val currentMonth = nowCal.get(Calendar.MONTH) + 1

    var selectedYear by remember { mutableIntStateOf(currentYear) }
    var selectedMonth by remember { mutableIntStateOf(currentMonth) }

    val yearOptions = remember(currentYear, selectedYear) {
        val base = ((currentYear - 5)..currentYear).toList().reversed()
        if (selectedYear !in base) (base + selectedYear).sortedDescending() else base
    }
    val monthOptions = remember { (1..12).toList() }

    val summary = remember(payments, expenses, selectedYear, selectedMonth) {
        calculateProfitsSummary(
            payments = payments,
            expenses = expenses,
            year = selectedYear,
            month = selectedMonth
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الأرباح", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // خانتا تحديد الشهر والسنة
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
                            text = "تحديد الشهر والسنة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                selectedYear = currentYear
                                selectedMonth = currentMonth
                            }
                        ) {
                            Text("الشهر الحالي", fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfitDropdownSelector(
                            label = "الشهر",
                            selectedValue = selectedMonth,
                            options = monthOptions,
                            formatOption = { monthNameArabic(it) },
                            onSelect = { selectedMonth = it },
                            modifier = Modifier.weight(1.3f)
                        )

                        ProfitDropdownSelector(
                            label = "السنة",
                            selectedValue = selectedYear,
                            options = yearOptions,
                            formatOption = { it.toString() },
                            onSelect = { selectedYear = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // أرباح الشهر المحدد
            ProfitPeriodCard(
                title = "أرباح شهر ${monthNameArabic(selectedMonth)} $selectedYear",
                revenue = summary.monthlyRevenue,
                expense = summary.monthlyExpense,
                profit = summary.monthlyProfit
            )

            // أرباح السنة المحددة (تحت الشهر المحدد)
            ProfitPeriodCard(
                title = "أرباح سنة $selectedYear كاملة",
                revenue = summary.yearlyRevenue,
                expense = summary.yearlyExpense,
                profit = summary.yearlyProfit
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfitDropdownSelector(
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

@Composable
private fun ProfitPeriodCard(
    title: String,
    revenue: Double,
    expense: Double,
    profit: Double
) {
    val isPositiveOrZero = profit >= 0.0
    // الكارت نفسه محايد (أبيض)، ولون الربح/الخسارة يظهر في خانة النتيجة فقط
    val resultBg = if (isPositiveOrZero) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer
    val resultLabelColor = if (isPositiveOrZero) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
    val profitColor = if (isPositiveOrZero) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "الإيرادات: $revenue ج.م",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "المصروفات: $expense ج.م",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Surface(
                color = resultBg,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPositiveOrZero) "صافي الربح" else "صافي الخسارة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = resultLabelColor,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$profit ج.م",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = profitColor
                    )
                }
            }
        }
    }
}

private data class ProfitsSummary(
    val monthlyRevenue: Double,
    val monthlyExpense: Double,
    val monthlyProfit: Double,
    val yearlyRevenue: Double,
    val yearlyExpense: Double,
    val yearlyProfit: Double
)

private fun calculateProfitsSummary(
    payments: List<Transaction>,
    expenses: List<Expense>,
    year: Int,
    month: Int
): ProfitsSummary {
    val cal = Calendar.getInstance()

    var monthlyRev = 0.0
    var yearlyRev = 0.0
    for (tx in payments) {
        cal.timeInMillis = tx.date
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        if (y == year) {
            yearlyRev += tx.amount
            if (m == month) {
                monthlyRev += tx.amount
            }
        }
    }

    var monthlyExp = 0.0
    var yearlyExp = 0.0
    for (exp in expenses) {
        cal.timeInMillis = exp.date
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        if (y == year) {
            yearlyExp += exp.amount
            if (m == month) {
                monthlyExp += exp.amount
            }
        }
    }

    return ProfitsSummary(
        monthlyRevenue = monthlyRev,
        monthlyExpense = monthlyExp,
        monthlyProfit = monthlyRev - monthlyExp,
        yearlyRevenue = yearlyRev,
        yearlyExpense = yearlyExp,
        yearlyProfit = yearlyRev - yearlyExp
    )
}
