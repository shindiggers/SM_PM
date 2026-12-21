package com.example.smmoney.views.budgets

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smmoney.R
import com.example.smmoney.misc.CurrencyExt
import kotlin.math.abs

import com.example.smmoney.theme.getBudgetStatusColors

@Composable
fun BudgetSummaryCardComponent(
    summary: BudgetSummary,
    progressPercent: Double,
    isCurrentPeriod: Boolean,
    showCents: Boolean,
    modifier: Modifier = Modifier
) {
    val statusColors = getBudgetStatusColors()
    val aheadPill = statusColors.aheadPill
    val behindPill = statusColors.behindPill

    // Signed currency formatting based on the actual value's true sign:
    // Positive (e.g. 250.0) -> £250.00
    // Negative (e.g. -250.0) -> -£250.00
    fun formatSignedAmount(amount: Double): String {
        val mag = abs(amount)
        val formatted = if (showCents) CurrencyExt.amountAsCurrency(mag) else CurrencyExt.amountAsCurrencyWithoutCents(mag)
        return if (amount < -0.0001) "-$formatted" else formatted
    }

    fun formatPositive(amount: Double): String {
        val mag = abs(amount)
        return if (showCents) CurrencyExt.amountAsCurrency(mag) else CurrencyExt.amountAsCurrencyWithoutCents(mag)
    }

    fun formatNegative(amount: Double): String {
        val mag = abs(amount)
        val formatted = if (showCents) CurrencyExt.amountAsCurrency(mag) else CurrencyExt.amountAsCurrencyWithoutCents(mag)
        return if (mag > 0.0001) "-$formatted" else formatted
    }

    fun formatDiff(amount: Double): String {
        val mag = abs(amount)
        return if (showCents) CurrencyExt.amountAsCurrency(mag) else CurrencyExt.amountAsCurrencyWithoutCents(mag)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Card Title: Centered "SUMMARY"
            Text(
                text = stringResource(R.string.BUDGET_SUMMARY_HEADER),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                ),
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Column Headers: "Actual" (LHS) vs "Budgeted" (RHS)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.BUDGET_LBL_ACTUAL),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.15f)
                )
                Spacer(modifier = Modifier.weight(1.1f))
                Text(
                    text = stringResource(R.string.BUDGET_LBL_BUDGETED),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1.15f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ================= ROW 1: INCOME =================
            val incomeAhead = summary.incomeVariance >= 0
            val incomePill = if (incomeAhead) aheadPill else behindPill
            val incomeVarText = if (incomeAhead) {
                stringResource(R.string.BUDGET_SUMMARY_AHEAD, formatDiff(summary.incomeVariance))
            } else {
                stringResource(R.string.BUDGET_SUMMARY_BEHIND, formatDiff(summary.incomeVariance))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Actual Income (Formatted according to true net sign: e.g. -£250 if negative, £250 if positive)
                Text(
                    text = formatSignedAmount(summary.actualIncome),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1.15f)
                )

                // Center: Income title & Variance Pill
                Column(
                    modifier = Modifier.weight(1.1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.BUDGETS_INCOME),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = incomePill.containerColor,
                        border = incomePill.border
                    ) {
                        Text(
                            text = incomeVarText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = incomePill.textColor,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Budgeted Income (Positive)
                Text(
                    text = formatPositive(summary.budgetedIncome),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1.15f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ================= ROW 2: EXPENSES =================
            val expenseAhead = summary.expenseVariance >= 0
            val expensePill = if (expenseAhead) aheadPill else behindPill
            val expenseVarText = if (expenseAhead) {
                stringResource(R.string.BUDGET_SUMMARY_AHEAD, formatDiff(summary.expenseVariance))
            } else {
                stringResource(R.string.BUDGET_SUMMARY_BEHIND, formatDiff(summary.expenseVariance))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Actual Expenses (Negative)
                Text(
                    text = formatNegative(summary.actualExpense),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1.15f)
                )

                // Center: Expenses title & Variance Pill
                Column(
                    modifier = Modifier.weight(1.1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.BUDGETS_EXPENSES),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = expensePill.containerColor,
                        border = expensePill.border
                    ) {
                        Text(
                            text = expenseVarText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = expensePill.textColor,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Budgeted Expenses (Negative)
                Text(
                    text = formatNegative(summary.budgetedExpense),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1.15f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(10.dp))

            // ================= ROW 3: NET POSITION =================
            val actualNetSurplus = summary.actualNet >= 0
            val netAhead = summary.netVariance >= 0
            val netPill = if (netAhead) aheadPill else behindPill
            val netVarText = if (netAhead) {
                stringResource(R.string.BUDGET_SUMMARY_AHEAD, formatDiff(summary.netVariance))
            } else {
                stringResource(R.string.BUDGET_SUMMARY_BEHIND, formatDiff(summary.netVariance))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Actual Net (Signed & Color-Coded)
                Column(modifier = Modifier.weight(1.15f)) {
                    Text(
                        text = if (actualNetSurplus) formatPositive(summary.actualNet) else formatNegative(summary.actualNet),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (actualNetSurplus) aheadPill.textColor else behindPill.textColor
                    )
                    Text(
                        text = if (actualNetSurplus) stringResource(R.string.BUDGET_SURPLUS) else stringResource(R.string.BUDGET_DEFICIT),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Center: Net Position title & Variance Pill
                Column(
                    modifier = Modifier.weight(1.1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.BUDGET_NET_POSITION),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = netPill.containerColor,
                        border = netPill.border
                    ) {
                        Text(
                            text = netVarText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = netPill.textColor,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Budgeted Net
                val budgetedNetSurplus = summary.budgetedNet >= 0
                Column(
                    modifier = Modifier.weight(1.15f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = if (budgetedNetSurplus) formatPositive(summary.budgetedNet) else formatNegative(summary.budgetedNet),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (budgetedNetSurplus) aheadPill.textColor else behindPill.textColor
                    )
                    Text(
                        text = if (budgetedNetSurplus) stringResource(R.string.BUDGET_SURPLUS) else stringResource(R.string.BUDGET_DEFICIT),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ================= TIMELINE PROGRESS BEAM WITH "TODAY" MARKER =================
            val animatedProgress by animateFloatAsState(
                targetValue = progressPercent.toFloat().coerceIn(0f, 1f),
                animationSpec = tween(durationMillis = 600),
                label = "progress_beam"
            )

            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth()
            ) {
                val totalWidth = maxWidth
                val clampedProgress = progressPercent.toFloat().coerceIn(0f, 1f)
                val markerOffset = (totalWidth * clampedProgress).coerceIn(0.dp, totalWidth)

                Column(modifier = Modifier.fillMaxWidth()) {
                    // Marker Label: "Today" (Only displayed during the active current cycle)
                    if (isCurrentPeriod && clampedProgress > 0.05f && clampedProgress < 0.95f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                        ) {
                            Text(
                                text = "Today",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .offset(x = markerOffset - 16.dp)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    // Progress Track and Fill
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        // Elapsed Progress
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .height(6.dp)
                                .background(MaterialTheme.colorScheme.primary)
                        )

                        // Leading Edge Pin Indicator
                        if (isCurrentPeriod && clampedProgress > 0.01f && clampedProgress < 0.99f) {
                            Box(
                                modifier = Modifier
                                    .offset(x = markerOffset - 1.dp)
                                    .width(2.dp)
                                    .height(6.dp)
                                    .background(MaterialTheme.colorScheme.onPrimary)
                            )
                        }
                    }
                }
            }
        }
    }
}
