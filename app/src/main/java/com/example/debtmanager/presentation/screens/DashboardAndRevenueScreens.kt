package com.example.debtmanager.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.debtmanager.domain.model.Transaction
import com.example.debtmanager.presentation.viewmodel.MainViewModel
import java.util.*

@Composable
fun DashboardScreen(
    onOpenClients: () -> Unit,
    onOpenRevenue: () -> Unit,
    onOpenExpenses: () -> Unit,
    onOpenProfits: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "طيبة",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "إدارة الحسابات والإيرادات والمصروفات والأرباح",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(36.dp))

        // أخضر = إيراد، أحمر = مصروف، تيل = هوية التطبيق، رمادي = أرباح/محايد
        DashboardButton(
            text = "العملاء",
            icon = Icons.Default.People,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            onClick = onOpenClients
        )

        Spacer(modifier = Modifier.height(14.dp))

        DashboardButton(
            text = "الإيراد",
            icon = Icons.Default.AccountBalanceWallet,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            onClick = onOpenRevenue
        )

        Spacer(modifier = Modifier.height(14.dp))

        DashboardButton(
            text = "المصروفات",
            icon = Icons.Default.ReceiptLong,
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            onClick = onOpenExpenses
        )

        Spacer(modifier = Modifier.height(14.dp))

        DashboardButton(
            text = "الأرباح",
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            onClick = onOpenProfits
        )
    }
}

@Composable
private fun DashboardButton(
    text: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.25f))
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevenueScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val payments by viewModel.allPayments.collectAsState()

    val nowCalendar = remember { Calendar.getInstance() }
    val currentYear = nowCalendar.get(Calendar.YEAR)
    val currentMonth = nowCalendar.get(Calendar.MONTH) + 1 // 1..12
    val currentDay = nowCalendar.get(Calendar.DAY_OF_MONTH)

    var selectedYear by remember { mutableIntStateOf(currentYear) }
    var selectedMonth by remember { mutableIntStateOf(currentMonth) }
    var selectedDay by remember { mutableIntStateOf(currentDay) }

    val maxDaysInSelectedMonth = remember(selectedYear, selectedMonth) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    LaunchedEffect(maxDaysInSelectedMonth) {
        if (selectedDay > maxDaysInSelectedMonth) {
            selectedDay = maxDaysInSelectedMonth
        }
    }

    val yearOptions = remember(currentYear, selectedYear) {
        val base = ((currentYear - 5)..currentYear).toList().reversed()
        if (selectedYear !in base) (base + selectedYear).sortedDescending() else base
    }
    val monthOptions = remember { (1..12).toList() }
    val dayOptions = remember(maxDaysInSelectedMonth) { (1..maxDaysInSelectedMonth).toList() }

    val (dailyRevenue, monthlyRevenue, yearlyRevenue) = remember(
        payments, selectedYear, selectedMonth, selectedDay
    ) {
        calculateRevenues(
            payments = payments,
            year = selectedYear,
            month = selectedMonth,
            day = selectedDay
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الإيرادات", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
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
                            text = "اختيار التاريخ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                selectedYear = currentYear
                                selectedMonth = currentMonth
                                selectedDay = currentDay
                            }
                        ) {
                            Text("اليوم الحالي", fontWeight = FontWeight.Bold)
                        }
                    }

                    // الشهر واليوم في صف، والسنة في صف مستقل عشان كل قيمة تظهر كاملة بدون اقتطاع
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DateDropdownSelector(
                            label = "الشهر",
                            selectedValue = selectedMonth,
                            options = monthOptions,
                            formatOption = { monthNameArabic(it) },
                            onSelect = { selectedMonth = it },
                            modifier = Modifier.weight(1.5f)
                        )

                        DateDropdownSelector(
                            label = "اليوم",
                            selectedValue = selectedDay,
                            options = dayOptions,
                            formatOption = { it.toString() },
                            onSelect = { selectedDay = it },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    DateDropdownSelector(
                        label = "السنة",
                        selectedValue = selectedYear,
                        options = yearOptions,
                        formatOption = { it.toString() },
                        onSelect = { selectedYear = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            RevenueSummaryCard(
                title = "الإيراد اليومي ($selectedDay ${monthNameArabic(selectedMonth)} $selectedYear)",
                amount = dailyRevenue,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                amountColor = MaterialTheme.colorScheme.tertiary
            )

            RevenueSummaryCard(
                title = "الإيراد الشهري (${monthNameArabic(selectedMonth)} $selectedYear)",
                amount = monthlyRevenue,
                containerColor = MaterialTheme.colorScheme.surface,
                amountColor = MaterialTheme.colorScheme.tertiary
            )

            RevenueSummaryCard(
                title = "الإيراد السنوي ($selectedYear)",
                amount = yearlyRevenue,
                containerColor = MaterialTheme.colorScheme.surface,
                amountColor = MaterialTheme.colorScheme.tertiary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateDropdownSelector(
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
private fun RevenueSummaryCard(
    title: String,
    amount: Double,
    containerColor: Color,
    amountColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$amount ج.م",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = amountColor
            )
        }
    }
}

private data class RevenueBreakdown(
    val daily: Double,
    val monthly: Double,
    val yearly: Double
)

private fun calculateRevenues(
    payments: List<Transaction>,
    year: Int,
    month: Int,
    day: Int
): RevenueBreakdown {
    var dailySum = 0.0
    var monthlySum = 0.0
    var yearlySum = 0.0

    val cal = Calendar.getInstance()

    for (tx in payments) {
        cal.timeInMillis = tx.date
        val txYear = cal.get(Calendar.YEAR)
        val txMonth = cal.get(Calendar.MONTH) + 1
        val txDay = cal.get(Calendar.DAY_OF_MONTH)

        if (txYear == year) {
            yearlySum += tx.amount
            if (txMonth == month) {
                monthlySum += tx.amount
                if (txDay == day) {
                    dailySum += tx.amount
                }
            }
        }
    }

    return RevenueBreakdown(
        daily = dailySum,
        monthly = monthlySum,
        yearly = yearlySum
    )
}

internal fun monthNameArabic(month: Int): String = when (month) {
    1 -> "يناير"
    2 -> "فبراير"
    3 -> "مارس"
    4 -> "أبريل"
    5 -> "مايو"
    6 -> "يونيو"
    7 -> "يوليو"
    8 -> "أغسطس"
    9 -> "سبتمبر"
    10 -> "أكتوبر"
    11 -> "نوفمبر"
    12 -> "ديسمبر"
    else -> month.toString()
}
