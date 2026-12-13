package com.example.smmoney.views.reports

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smmoney.misc.CalExt
import com.example.smmoney.misc.CurrencyExt
import com.example.smmoney.misc.Enums
import com.example.smmoney.misc.Prefs
import com.example.smmoney.theme.SMMoneyTheme
import java.util.GregorianCalendar

fun setSurplusDeficitScreenContent(composeView: ComposeView, onBack: () -> Unit) {
    composeView.setContent {
        SMMoneyTheme {
            SurplusDeficitScreen(onBack = onBack)
        }
    }
}

@Composable
fun SurplusDeficitScreen(onBack: () -> Unit) {
    var selectedCategoryForDrillIn by remember { mutableStateOf<String?>(null) }
    var reportData by remember { mutableStateOf<SurplusDeficitReportData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var activePeriodType by remember { mutableIntStateOf(Enums.kBudgetPeriodMonth) }
    var periodMenuOpen by remember { mutableStateOf(false) }
    var currentDate by remember { mutableStateOf(GregorianCalendar()) }

    LaunchedEffect(currentDate, activePeriodType) {
        isLoading = true
        reportData = SurplusDeficitEngine.generateReport(
            date = currentDate,
            periodType = activePeriodType
        )
        isLoading = false
    }

    val homeCurrency = Prefs.getStringPref(Prefs.HOMECURRENCYCODE)

    if (selectedCategoryForDrillIn != null) {
        PeriodGroupedTransactionsScreen(
            categoryName = selectedCategoryForDrillIn!!,
            baseDate = currentDate,
            periodType = activePeriodType,
            onBack = { selectedCategoryForDrillIn = null }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Income & Expense Statement",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        reportData?.let { data ->
                            Text(
                                text = data.periodLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Box {
                        OutlinedButton(
                            onClick = { periodMenuOpen = true },
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            val label = when (activePeriodType) {
                                Enums.kBudgetPeriodQuarter -> "Quarterly"
                                Enums.kBudgetPeriodYear -> "Annual"
                                else -> "Monthly"
                            }
                            Text(label, style = MaterialTheme.typography.labelMedium)
                            Icon(Icons.Default.ExpandMore, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        DropdownMenu(
                            expanded = periodMenuOpen,
                            onDismissRequest = { periodMenuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Monthly") },
                                onClick = {
                                    activePeriodType = Enums.kBudgetPeriodMonth
                                    periodMenuOpen = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Quarterly") },
                                onClick = {
                                    activePeriodType = Enums.kBudgetPeriodQuarter
                                    periodMenuOpen = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Annual") },
                                onClick = {
                                    activePeriodType = Enums.kBudgetPeriodYear
                                    periodMenuOpen = false
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        if (isLoading || reportData == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val data = reportData!!
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Period Navigation Bar: < Date >
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            val cal = currentDate.clone() as GregorianCalendar
                            currentDate = when (activePeriodType) {
                                Enums.kBudgetPeriodQuarter -> CalExt.subtractMonths(cal, 3)
                                Enums.kBudgetPeriodYear -> CalExt.addYears(cal, -1)
                                else -> CalExt.subtractMonths(cal, 1)
                            }
                        }) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Period")
                        }

                        Text(
                            text = data.periodLabel,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        IconButton(onClick = {
                            val cal = currentDate.clone() as GregorianCalendar
                            currentDate = when (activePeriodType) {
                                Enums.kBudgetPeriodQuarter -> CalExt.addMonths(cal, 3)
                                Enums.kBudgetPeriodYear -> CalExt.addYears(cal, 1)
                                else -> CalExt.addMonths(cal, 1)
                            }
                        }) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "Next Period")
                        }
                    }
                }

                // Top Summary Card: Surplus / Deficit & Savings Rate
                item {
                    SurplusSummaryCard(data = data, currency = homeCurrency)
                }

                // Section: Income Categories
                item {
                    CategoryGroupCard(
                        title = "Income",
                        categories = data.incomeCategories,
                        total = data.totalIncome,
                        currency = homeCurrency,
                        isIncome = true,
                        onCategoryClick = { selectedCategoryForDrillIn = it }
                    )
                }

                // Section: Expense Categories
                item {
                    CategoryGroupCard(
                        title = "Expenses",
                        categories = data.expenseCategories,
                        total = data.totalExpenses,
                        currency = homeCurrency,
                        isIncome = false,
                        onCategoryClick = { selectedCategoryForDrillIn = it }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
private fun SurplusSummaryCard(data: SurplusDeficitReportData, currency: String) {
    val isSurplus = data.netSurplus >= 0
    val netColor = if (isSurplus) Color(0xFF2E7D32) else Color(0xFFC62828)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (isSurplus) "NET SURPLUS" else "NET DEFICIT",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                color = netColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = CurrencyExt.amountAsCurrency(data.netSurplus, currency),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                data.savingsRate?.let { rate ->
                    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = netColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "Savings Rate: ${String.format(locale, "%.1f", rate)}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = netColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Total Income",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyExt.amountAsCurrency(data.totalIncome, currency),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF2E7D32)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Total Expenses",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyExt.amountAsCurrency(data.totalExpenses, currency),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFFC62828)
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryGroupCard(
    title: String,
    categories: List<CategorySparklineItem>,
    total: Double,
    currency: String,
    isIncome: Boolean,
    onCategoryClick: (String) -> Unit
) {
    val totalColor = if (isIncome) Color(0xFF2E7D32) else Color(0xFFC62828)

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title.uppercase(),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = CurrencyExt.amountAsCurrency(total, currency),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = totalColor
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            if (categories.isEmpty()) {
                Text(
                    text = "No $title recorded for this period",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                categories.forEachIndexed { idx, cat ->
                    CategorySparklineRow(
                        item = cat,
                        currency = currency,
                        onClick = { onCategoryClick(cat.categoryName) }
                    )
                    if (idx < categories.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategorySparklineRow(
    item: CategorySparklineItem,
    currency: String,
    onClick: () -> Unit
) {
    val sparklineColor = if (item.isIncome) Color(0xFF2E7D32) else Color(0xFF1E88E5)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.categoryName,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = CurrencyExt.amountAsCurrency(item.currentPeriodAmount, currency),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Micro Sparkline (approx 90dp wide by 28dp high)
        Box(
            modifier = Modifier
                .width(90.dp)
                .height(28.dp)
                .padding(horizontal = 4.dp)
        ) {
            SparklineCanvas(
                values = item.trailingValues,
                lineColor = sparklineColor
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = "Drill into period transactions",
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.size(12.dp)
        )
    }
}
