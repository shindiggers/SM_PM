package com.example.smmoney.views.reports

import android.content.Intent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smmoney.R
import com.example.smmoney.misc.PMGlobal
import com.example.smmoney.records.FilterClass
import com.example.smmoney.views.charts.compose.CashFlowChart
import com.example.smmoney.theme.SMMoneyTheme
import com.example.smmoney.views.charts.compose.CreditCardSummaryList
import com.example.smmoney.views.charts.compose.NetWorthChart

fun setReportsHubScreenContent(
    composeView: ComposeView,
    onOpenBalanceSheet: () -> Unit,
    onOpenSurplusDeficit: () -> Unit
) {
    composeView.setContent {
        SMMoneyTheme {
            ReportsHubScreen(
                onOpenBalanceSheet = onOpenBalanceSheet,
                onOpenSurplusDeficit = onOpenSurplusDeficit
            )
        }
    }
}

@Composable
fun ReportsHubScreen(
    onOpenBalanceSheet: () -> Unit = {},
    onOpenSurplusDeficit: () -> Unit = {}
) {
    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp, top = 20.dp)
        ) {
            Text(
                text = stringResource(R.string.GENERAL_REPORTS),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 20.dp, start = 4.dp)
            )

            // Section 1: Financial Statements
            ReportsSectionHeader(title = "Financial Statements")
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ReportStatementActionRow(
                        icon = Icons.Default.AccountBalance,
                        title = "Personal Balance Sheet",
                        subtitle = "Comparative statement of assets, liabilities, and net worth",
                        badge = "Comparative",
                        badgeColor = MaterialTheme.colorScheme.primaryContainer,
                        badgeTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = onOpenBalanceSheet
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ReportStatementActionRow(
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        title = "Income & Expense Statement",
                        subtitle = "Surplus/deficit, savings rate, and category trend sparklines",
                        badge = "P&L",
                        badgeColor = MaterialTheme.colorScheme.secondaryContainer,
                        badgeTextColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = onOpenSurplusDeficit
                    )
                }
            }

        Spacer(modifier = Modifier.height(28.dp))

        // Section 2: Visual Insights & Trends
        ReportsSectionHeader(title = "Visual Trends")
        NetWorthChart()

        Spacer(modifier = Modifier.height(28.dp))
        CashFlowChart()

        Spacer(modifier = Modifier.height(28.dp))
        CreditCardSummaryList()

        Spacer(modifier = Modifier.height(28.dp))

        // Section 3: Spending & Ledger Breakdowns
        ReportsSectionHeader(title = "Breakdown Reports")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ReportMiniCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.PieChart,
                title = stringResource(R.string.GENERAL_CATEGORY_TITLE),
                subtitle = "Spending by category",
                onClick = {
                    val f = FilterClass()
                    val ds = CategoryReportDataSource(f)
                    val intent = Intent(context, ReportsActivity::class.java)
                    PMGlobal.datasource = ds
                    context.startActivity(intent)
                }
            )
            ReportMiniCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.People,
                title = stringResource(R.string.GENERAL_PAYEE_TITLE),
                subtitle = "Spending by payee",
                onClick = {
                    val f = FilterClass()
                    val ds = PayeeReportDataSource(f)
                    val intent = Intent(context, ReportsActivity::class.java)
                    PMGlobal.datasource = ds
                    context.startActivity(intent)
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ReportMiniCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.AccountBalanceWallet,
                title = stringResource(R.string.GENERAL_ACCOUNTS),
                subtitle = "Breakdown by account",
                onClick = {
                    val f = FilterClass()
                    val ds = AccountsReportDataSource(f)
                    val intent = Intent(context, ReportsActivity::class.java)
                    PMGlobal.datasource = ds
                    context.startActivity(intent)
                }
            )
            ReportMiniCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Class,
                title = stringResource(R.string.GENERAL_CLASSES),
                subtitle = "Breakdown by class & tag",
                onClick = {
                    val f = FilterClass()
                    val ds = ClassReportDataSource(f)
                    val intent = Intent(context, ReportsActivity::class.java)
                    PMGlobal.datasource = ds
                    context.startActivity(intent)
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ReportsSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
    )
}

@Composable
private fun ReportStatementActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String,
    badgeColor: Color,
    badgeTextColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 2.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeTextColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
private fun ReportMiniCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
