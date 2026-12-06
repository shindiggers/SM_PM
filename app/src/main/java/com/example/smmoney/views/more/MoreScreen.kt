package com.example.smmoney.views.more

import android.content.Intent
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smmoney.R
import com.example.smmoney.prefs.CurrencyPrefsActivity
import com.example.smmoney.prefs.DataTransfersPrefsActivity
import com.example.smmoney.prefs.DisplayOptionsPrefsActivity
import com.example.smmoney.prefs.MainPrefsActivity
import com.example.smmoney.prefs.ManagedListsPrefsActivity
import com.example.smmoney.prefs.NotificationPrefsActivity
import com.example.smmoney.prefs.SecurityPrefsActivity
import com.example.smmoney.views.lookups.LookupsListActivity

fun setMoreScreenContent(composeView: ComposeView) {
    composeView.setContent {
        MaterialTheme {
            MoreScreen()
        }
    }
}

@Composable
fun MoreScreen() {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Text(
            text = stringResource(R.string.GENERAL_MORE),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 20.dp, start = 4.dp)
        )

        // Group 1: Preferences & Settings
        MoreSectionHeader(title = stringResource(R.string.PREFERENCES_TITLE))
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                MoreActionRow(
                    icon = Icons.Default.Settings,
                    title = stringResource(R.string.PREFERENCES_TITLE),
                    subtitle = "General preferences and application settings"
                ) {
                    context.startActivity(Intent(context, MainPrefsActivity::class.java))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                MoreActionRow(
                    icon = Icons.Default.DisplaySettings,
                    title = stringResource(R.string.PREFS_VIEWOPTIONS),
                    subtitle = "Theme, fonts, and register display options"
                ) {
                    context.startActivity(Intent(context, DisplayOptionsPrefsActivity::class.java))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                MoreActionRow(
                    icon = Icons.Default.MonetizationOn,
                    title = stringResource(R.string.ACCOUNT_CURRENCY_LABEL),
                    subtitle = "Default currency, symbols, and formatting"
                ) {
                    context.startActivity(Intent(context, CurrencyPrefsActivity::class.java))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                MoreActionRow(
                    icon = Icons.Default.Security,
                    title = stringResource(R.string.PREFS_SECURITY),
                    subtitle = "PIN protection, biometric unlock, and security delay"
                ) {
                    context.startActivity(Intent(context, SecurityPrefsActivity::class.java))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                MoreActionRow(
                    icon = Icons.Default.Notifications,
                    title = stringResource(R.string.PREFERENCES_NOTIFICATIONS_TITLE),
                    subtitle = "Repeating transaction reminders and notifications"
                ) {
                    context.startActivity(Intent(context, NotificationPrefsActivity::class.java))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Group 2: Data Transfers & Sync
        MoreSectionHeader(title = stringResource(R.string.PREFS_DATATRANFER))
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                MoreActionRow(
                    icon = Icons.Default.SwapHoriz,
                    title = stringResource(R.string.TOOLS_FILETRANSFERS),
                    subtitle = "Import and export QIF, CSV, OFX data"
                ) {
                    context.startActivity(Intent(context, DataTransfersPrefsActivity::class.java))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Group 3: Managed Lists
        MoreSectionHeader(title = stringResource(R.string.PREFS_MANAGEDLISTS))
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                MoreActionRow(
                    icon = Icons.Default.Category,
                    title = stringResource(R.string.GENERAL_CATEGORY_TITLE),
                    subtitle = "Manage income and expense categories"
                ) {
                    val intent = Intent(context, LookupsListActivity::class.java).apply {
                        putExtra("type", 5) // Category ID
                        putExtra("dontShowPass", "")
                    }
                    context.startActivity(intent)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                MoreActionRow(
                    icon = Icons.Default.People,
                    title = stringResource(R.string.GENERAL_PAYEE_TITLE),
                    subtitle = "Manage payees and default assignments"
                ) {
                    val intent = Intent(context, LookupsListActivity::class.java).apply {
                        putExtra("type", 4) // Payee ID
                        putExtra("dontShowPass", "")
                    }
                    context.startActivity(intent)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                MoreActionRow(
                    icon = Icons.Default.Class,
                    title = stringResource(R.string.GENERAL_CLASSES),
                    subtitle = "Manage classes and project tags"
                ) {
                    val intent = Intent(context, LookupsListActivity::class.java).apply {
                        putExtra("type", 6) // Class ID
                        putExtra("dontShowPass", "")
                    }
                    context.startActivity(intent)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                MoreActionRow(
                    icon = Icons.Default.Tune,
                    title = stringResource(R.string.PREFS_MANAGEDLISTS),
                    subtitle = "View and configure all managed lists"
                ) {
                    context.startActivity(Intent(context, ManagedListsPrefsActivity::class.java))
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun MoreSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun MoreActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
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
