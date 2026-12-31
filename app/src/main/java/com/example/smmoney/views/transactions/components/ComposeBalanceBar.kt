package com.example.smmoney.views.transactions.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smmoney.R
import com.example.smmoney.misc.Enums

@Composable
fun ComposeBalanceBar(
    currentBalanceType: Int,
    balanceAmountStr: String,
    onPreviousBalanceType: () -> Unit,
    onNextBalanceType: () -> Unit,
    onBalanceTypeClicked: () -> Unit,
    modifier: Modifier = Modifier,
    applyNavigationBarsPadding: Boolean = false,
) {
    val typeLabel = when (currentBalanceType) {
        Enums.kBalanceTypeCleared -> stringResource(R.string.SHOW_BALANCES_CLEARED)
        Enums.kBalanceTypeFuture -> stringResource(R.string.SHOW_BALANCES_OVERALL)
        Enums.kBalanceTypeAvailableFunds -> stringResource(R.string.SHOW_BALANCES_AVAILABLEFUNDS)
        Enums.kBalanceTypeAvailableCredit -> stringResource(R.string.SHOW_BALANCES_AVAILABLECREDIT)
        else -> stringResource(R.string.SHOW_BALANCES_CURRENT)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 3.dp,
        shadowElevation = 4.dp
    ) {
        val rowModifier = if (applyNavigationBarsPadding) {
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(52.dp)
                .padding(horizontal = 8.dp)
        } else {
            Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 8.dp)
        }

        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Previous arrow
            IconButton(
                onClick = onPreviousBalanceType,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous Balance Type",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            // Clickable Center Section (tapping opens Future Balance options when in Future mode, or toggles)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onBalanceTypeClicked)
                    .padding(vertical = 4.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = Pair(typeLabel, balanceAmountStr),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "BalanceBarContent"
                ) { (label, amount) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "$label: ",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = amount,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Next arrow
            IconButton(
                onClick = onNextBalanceType,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next Balance Type",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
