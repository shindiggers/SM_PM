package com.example.smmoney.views.budgets

import android.database.Cursor
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.smmoney.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smmoney.database.AccountDB
import com.example.smmoney.database.Database
import com.example.smmoney.misc.Enums
import com.example.smmoney.records.AccountClass
import com.example.smmoney.records.CategoryClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ScopeItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val isIncluded: Boolean
)

enum class BudgetScopeMode {
    CATEGORIES,
    ACCOUNTS
}

@Composable
fun BudgetScopeSelectionScreen(
    mode: BudgetScopeMode,
    onNavigateBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    val items = remember { mutableStateListOf<ScopeItem>() }

    suspend fun loadData() {
        withContext(Dispatchers.IO) {
            val list = mutableListOf<ScopeItem>()
            if (mode == BudgetScopeMode.CATEGORIES) {
                val cursor: Cursor? = Database.rawQuery(
                    "SELECT categoryID FROM categories WHERE deleted=0 AND category != '' ORDER BY UPPER(category)",
                    null
                )
                cursor?.use {
                    while (it.moveToNext()) {
                        val cat = CategoryClass(it.getInt(0))
                        cat.hydrate()
                        val typeStr = if (cat.type == Enums.kCategoryIncome) "Income" else "Expense"
                        list.add(
                            ScopeItem(
                                id = cat.categoryID,
                                title = cat.category ?: "",
                                subtitle = typeStr,
                                isIncluded = cat.includeInBudgets
                            )
                        )
                    }
                }
            } else {
                val accounts = AccountDB.queryOnViewType(Enums.kViewAccountsAll) ?: emptyList()
                for (acc in accounts) {
                    acc.hydrate()
                    val typeStr = acc.typeAsString() ?: ""
                    list.add(
                        ScopeItem(
                            id = acc.accountID,
                            title = acc.account ?: "",
                            subtitle = typeStr,
                            isIncluded = acc.includeInBudgets
                        )
                    )
                }
            }
            withContext(Dispatchers.Main) {
                items.clear()
                items.addAll(list)
                isLoading = false
            }
        }
    }

    LaunchedEffect(mode) {
        isLoading = true
        loadData()
    }

    fun toggleItem(item: ScopeItem) {
        val index = items.indexOfFirst { it.id == item.id }
        if (index != -1) {
            val updated = item.copy(isIncluded = !item.isIncluded)
            items[index] = updated
            // Persist to database in background
            Thread {
                if (mode == BudgetScopeMode.CATEGORIES) {
                    val cat = CategoryClass(item.id)
                    cat.hydrate()
                    cat.includeInBudgets = updated.isIncluded
                    cat.saveToDatabase()
                } else {
                    val acc = AccountClass(item.id)
                    acc.hydrate()
                    acc.includeInBudgets = updated.isIncluded
                    acc.saveToDatabase()
                }
            }.start()
        }
    }

    fun setAll(included: Boolean) {
        val updatedList = items.map { it.copy(isIncluded = included) }
        items.clear()
        items.addAll(updatedList)
        Thread {
            if (mode == BudgetScopeMode.CATEGORIES) {
                Database.execSQL(
                    "UPDATE categories SET includeInBudgets=" + (if (included) 1 else 0) + " WHERE deleted=0",
                    null
                )
            } else {
                Database.execSQL(
                    "UPDATE accounts SET includeInBudgets=" + (if (included) 1 else 0) + " WHERE deleted=0",
                    null
                )
            }
        }.start()
    }

    val filteredItems = remember(items.toList(), searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) items.toList()
        else items.filter { it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q) }
    }

    val totalCount = items.size
    val includedCount = items.count { it.isIncluded }

    val screenTitle = if (mode == BudgetScopeMode.CATEGORIES) {
        stringResource(R.string.BUDGET_CATEGORIES_IN_BUDGETS)
    } else {
        stringResource(R.string.BUDGET_ACCOUNTS_IN_BUDGETS)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = screenTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = stringResource(R.string.BUDGET_ITEMS_INCLUDED_SUMMARY, includedCount, totalCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.GENERAL_BACK)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Search Bar
            val searchPlaceholder = if (mode == BudgetScopeMode.CATEGORIES) {
                stringResource(R.string.BUDGET_SEARCH_CATEGORIES_HINT)
            } else {
                stringResource(R.string.BUDGET_SEARCH_ACCOUNTS_HINT)
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(searchPlaceholder) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.GENERAL_CLEAR))
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Select All / Deselect All Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { setAll(true) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(stringResource(R.string.SELECT_ALL), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                }

                OutlinedButton(
                    onClick = { setAll(false) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(stringResource(R.string.DESELECT_ALL), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (filteredItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.BUDGET_NO_MATCHES),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(filteredItems, key = { it.id }) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { toggleItem(item) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (item.subtitle.isNotEmpty()) {
                                        Text(
                                            text = item.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Checkbox(
                                    checked = item.isIncluded,
                                    onCheckedChange = { toggleItem(item) }
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
