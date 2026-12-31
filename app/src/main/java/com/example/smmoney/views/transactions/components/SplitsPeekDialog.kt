package com.example.smmoney.views.transactions.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.example.smmoney.misc.CurrencyExt
import com.example.smmoney.records.SplitsClass
import com.example.smmoney.theme.expenseOrNegative
import com.example.smmoney.theme.incomeOrPositive
import com.example.smmoney.repositories.TransactionRegisterItem
import com.example.smmoney.repositories.TransactionRepository

/**
 * Intelligent position provider that anchors the peek card directly to the Split chip:
 * 1. Left-aligned with the chip's left coordinate.
 * 2. Immediately below or above the chip depending on available window space.
 */
class AnchoredPeekPositionProvider(
    private val onPlacementDetermined: (isBelow: Boolean) -> Unit = {}
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset {
        val isLtr = layoutDirection == LayoutDirection.Ltr
        // Align with anchor chip, clamped to screen bounds
        val maxAllowedX = windowSize.width - popupContentSize.width - 12
        val targetX = if (isLtr) anchorBounds.left else anchorBounds.right - popupContentSize.width
        val x = targetX.coerceIn(12, maxAllowedX.coerceAtLeast(12))

        val spaceBelow = windowSize.height - anchorBounds.bottom
        val spaceAbove = anchorBounds.top

        val isBelow = spaceBelow >= popupContentSize.height + 12 || spaceBelow >= spaceAbove
        onPlacementDetermined(isBelow)

        val y = if (isBelow) {
            anchorBounds.bottom + 4
        } else {
            (anchorBounds.top - popupContentSize.height - 4).coerceAtLeast(8)
        }

        return IntOffset(x, y)
    }
}

/**
 * Ultra-compact "Peek" popup anchored directly to the Split chip:
 * - 1/3 narrower (~185dp)
 * - Emerges directly from the chip with scale animation on enter
 * - Gracefully shrinks back into the chip on dismissal before unmounting
 */
@Composable
fun SplitsPeekDialog(
    item: TransactionRegisterItem,
    onDismissRequest: () -> Unit
) {
    var splits by remember { mutableStateOf<List<SplitsClass>?>(null) }
    var isPlacedBelow by remember { mutableStateOf(true) }

    // MutableTransitionState manages enter and exit transitions gracefully.
    // When targetState becomes false, AnimatedVisibility runs the exit animation
    // and only fires onDismissRequest after the shrink animation completes.
    val transitionState = remember {
        MutableTransitionState(false).apply {
            targetState = true
        }
    }

    LaunchedEffect(item.transactionId) {
        splits = TransactionRepository.getSplitsForTransaction(item.transactionId)
    }

    // When the exit animation completes (targetState == false and currentState == false), notify parent
    LaunchedEffect(transitionState.currentState, transitionState.targetState) {
        if (!transitionState.targetState && !transitionState.currentState) {
            onDismissRequest()
        }
    }

    val positionProvider = remember {
        AnchoredPeekPositionProvider { isBelow ->
            isPlacedBelow = isBelow
        }
    }

    val triggerDismissAnimation = {
        transitionState.targetState = false
    }

    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = triggerDismissAnimation,
        properties = PopupProperties(
            focusable = true,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        val transformOrigin = if (isPlacedBelow) TransformOrigin(0f, 0f) else TransformOrigin(0f, 1f)

        AnimatedVisibility(
            visibleState = transitionState,
            enter = scaleIn(
                initialScale = 0.15f,
                transformOrigin = transformOrigin,
                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(140)),
            exit = scaleOut(
                targetScale = 0.15f,
                transformOrigin = transformOrigin,
                animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(120))
        ) {
            Surface(
                modifier = Modifier
                    .width(185.dp)
                    .heightIn(max = 260.dp),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                tonalElevation = 8.dp,
                shadowElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    // Header: "Splits (X)" and Close icon
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Splits (${splits?.size ?: ""})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp
                        )

                        IconButton(
                            onClick = triggerDismissAnimation,
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        modifier = Modifier.padding(vertical = 3.dp)
                    )

                    // Splits Breakdown
                    if (splits == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp))
                        }
                    } else if (splits!!.isEmpty()) {
                        Text(
                            text = "No splits recorded",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 6.dp),
                            fontSize = 11.sp
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f, fill = false),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            items(splits!!) { split ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = split.category?.ifEmpty { "Uncategorized" } ?: "Uncategorized",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 11.sp,
                                            maxLines = 1
                                        )
                                        if (!split.memo.isNullOrBlank() || !split.className.isNullOrBlank()) {
                                            val sub = listOfNotNull(
                                                split.memo?.takeIf { it.isNotBlank() },
                                                split.className?.takeIf { it.isNotBlank() }
                                            ).joinToString(" • ")
                                            Text(
                                                text = sub,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 9.5.sp,
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    val isDeposit = split.amount > 0
                                    val amountColor = if (isDeposit) {
                                        MaterialTheme.colorScheme.incomeOrPositive
                                    } else {
                                        MaterialTheme.colorScheme.expenseOrNegative
                                    }

                                    Text(
                                        text = CurrencyExt.amountAsCurrency(split.amount, item.accountCurrency),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = amountColor,
                                        fontSize = 12.sp
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f))
                            }
                        }
                    }
                }
            }
        }
    }
}
