package com.example.smmoney.views.reports

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.ExpandLess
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
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.smmoney.misc.Prefs
import com.example.smmoney.theme.SMMoneyTheme
import java.util.GregorianCalendar

fun setBalanceSheetScreenContent(composeView: ComposeView, onBack: () -> Unit) {
    composeView.setContent {
        SMMoneyTheme {
            BalanceSheetScreen(onBack = onBack)
        }
    }
}

@Composable
fun BalanceSheetScreen(onBack: () -> Unit) {
    var reportData by remember { mutableStateOf<BalanceSheetReportData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedInterval by remember { mutableStateOf(ComparisonInterval.ONE_MONTH) }
    var intervalMenuOpen by remember { mutableStateOf(false) }
    val baseDate by remember { mutableStateOf(GregorianCalendar()) }

    // Section collapse state: Section index -> isExpanded
    val expandedSections = remember {
        mutableStateMapOf(
            BalanceSheetSectionType.FIXED_ASSETS to true,
            BalanceSheetSectionType.CURRENT_ASSETS to true,
            BalanceSheetSectionType.CURRENT_LIABILITIES to true,
            BalanceSheetSectionType.LONG_TERM_LIABILITIES to true
        )
    }

    LaunchedEffect(selectedInterval) {
        isLoading = true
        reportData = BalanceSheetEngine.generateReport(
            baseDate = baseDate,
            interval = selectedInterval
        )
        isLoading = false
    }

    val homeCurrency = Prefs.getStringPref(Prefs.HOMECURRENCYCODE)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Personal Balance Sheet",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        reportData?.let { data ->
                            Text(
                                text = "As of ${CalExt.descriptionWithMediumDate(data.baseDate)} vs ${CalExt.descriptionWithMediumDate(data.previousDate)}",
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
                            onClick = { intervalMenuOpen = true },
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(selectedInterval.label, style = MaterialTheme.typography.labelMedium)
                            Icon(Icons.Default.ExpandMore, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        DropdownMenu(
                            expanded = intervalMenuOpen,
                            onDismissRequest = { intervalMenuOpen = false }
                        ) {
                            ComparisonInterval.entries.forEach { interval ->
                                DropdownMenuItem(
                                    text = { Text(interval.label) },
                                    onClick = {
                                        selectedInterval = interval
                                        intervalMenuOpen = false
                                    }
                                )
                            }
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
                // Top Summary Sticky Card: Net Worth, Assets, Liabilities
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    NetWorthSummaryCard(data = data, currency = homeCurrency)
                }

                // Strict Section 1: Fixed / Long-Term Assets
                item {
                    BalanceSheetSectionView(
                        section = data.fixedAssets,
                        currency = homeCurrency,
                        isExpanded = expandedSections[BalanceSheetSectionType.FIXED_ASSETS] ?: true,
                        onToggleExpand = {
                            expandedSections[BalanceSheetSectionType.FIXED_ASSETS] =
                                !(expandedSections[BalanceSheetSectionType.FIXED_ASSETS] ?: true)
                        }
                    )
                }

                // Strict Section 2: Current / Liquid Assets
                item {
                    BalanceSheetSectionView(
                        section = data.currentAssets,
                        currency = homeCurrency,
                        isExpanded = expandedSections[BalanceSheetSectionType.CURRENT_ASSETS] ?: true,
                        onToggleExpand = {
                            expandedSections[BalanceSheetSectionType.CURRENT_ASSETS] =
                                !(expandedSections[BalanceSheetSectionType.CURRENT_ASSETS] ?: true)
                        }
                    )
                }

                // Strict Section 3: Current Liabilities
                item {
                    BalanceSheetSectionView(
                        section = data.currentLiabilities,
                        currency = homeCurrency,
                        isExpanded = expandedSections[BalanceSheetSectionType.CURRENT_LIABILITIES] ?: true,
                        onToggleExpand = {
                            expandedSections[BalanceSheetSectionType.CURRENT_LIABILITIES] =
                                !(expandedSections[BalanceSheetSectionType.CURRENT_LIABILITIES] ?: true)
                        }
                    )
                }

                // Strict Section 4: Long-Term Liabilities
                item {
                    BalanceSheetSectionView(
                        section = data.longTermLiabilities,
                        currency = homeCurrency,
                        isExpanded = expandedSections[BalanceSheetSectionType.LONG_TERM_LIABILITIES] ?: true,
                        onToggleExpand = {
                            expandedSections[BalanceSheetSectionType.LONG_TERM_LIABILITIES] =
                                !(expandedSections[BalanceSheetSectionType.LONG_TERM_LIABILITIES] ?: true)
                        }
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
private fun NetWorthSummaryCard(data: BalanceSheetReportData, currency: String) {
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
                text = "NET WORTH",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = CurrencyExt.amountAsCurrency(data.netWorthCurrent, currency),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                VariancePill(variance = data.netWorthVariance, percentage = data.netWorthPercentageChange, currency = currency)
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
                        text = "Total Assets",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyExt.amountAsCurrency(data.totalAssetsCurrent, currency),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF2E7D32)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Total Liabilities",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyExt.amountAsCurrency(kotlin.math.abs(data.totalLiabilitiesCurrent), currency),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFFC62828)
                    )
                }
            }
        }
    }
}

@Composable
private fun BalanceSheetSectionView(
    section: BalanceSheetSection,
    currency: String,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Header Row (Clickable to collapse/expand)
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onToggleExpand)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(${section.items.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = CurrencyExt.amountAsCurrency(section.totalCurrent, currency),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        VariancePill(variance = section.variance, percentage = section.percentageChange, currency = currency)
                    }
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    if (section.items.isEmpty()) {
                        Text(
                            text = "No accounts in this section",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        section.items.forEachIndexed { idx, item ->
                            BalanceSheetAccountRow(item = item, currency = currency)
                            if (idx < section.items.size - 1) {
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
    }
}

@Composable
private fun BalanceSheetAccountRow(item: BalanceSheetItem, currency: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Prior: " + CurrencyExt.amountAsCurrency(item.previousBalance, currency),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = CurrencyExt.amountAsCurrency(item.currentBalance, currency),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            VariancePill(variance = item.variance, percentage = item.percentageChange, currency = currency)
        }
    }
}

@Composable
private fun VariancePill(variance: Double, percentage: Double?, currency: String) {
    if (variance == 0.0) {
        Text(
            text = "0.0%",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }

    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    val isPositive = variance > 0
    val color = if (isPositive) Color(0xFF2E7D32) else Color(0xFFC62828)
    val prefix = if (isPositive) "+" else ""
    val text = if (percentage != null) {
        "$prefix${String.format(locale, "%.1f", percentage)}%"
    } else {
        "$prefix${CurrencyExt.amountAsCurrency(variance, currency)}"
    }

    Surface(
        shape = RoundedCornerShape(4.dp),
        color = color.copy(alpha = 0.12f),
        modifier = Modifier.padding(top = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
        )
    }
}
