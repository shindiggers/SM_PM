package com.example.smmoney.views.lookups

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SubdirectoryArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.smmoney.R
import com.example.smmoney.misc.Enums
import kotlinx.coroutines.android.awaitFrame
import kotlinx.coroutines.launch

@Composable
fun ManagedListScreen(
    type: LookupType,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<LookupEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryTab by remember { mutableIntStateOf(0) } // 0: All, 1: Expenses, 2: Income

    // Dialog state
    var showAddDialog by remember { mutableStateOf(false) }
    var parentCategoryForSubcategory by remember { mutableStateOf<LookupEntry?>(null) }
    var itemToRename by remember { mutableStateOf<LookupEntry?>(null) }
    var itemToDelete by remember { mutableStateOf<LookupEntry?>(null) }

    fun refresh() {
        coroutineScope.launch {
            isLoading = true
            items = LookupRepository.getItems(type)
            isLoading = false
        }
    }

    LaunchedEffect(type) {
        refresh()
    }

    val screenTitle = when (type) {
        LookupType.CATEGORY -> stringResource(R.string.GENERAL_CATEGORY_TITLE)
        LookupType.PAYEE -> stringResource(R.string.GENERAL_PAYEE_TITLE)
        LookupType.CLASS -> stringResource(R.string.GENERAL_CLASSES)
        LookupType.ID -> stringResource(R.string.GENERAL_ID_TITLE)
    }

    val filteredItems = remember(items, searchQuery, selectedCategoryTab, type) {
        val query = searchQuery.trim().lowercase()
        items.filter { entry ->
            val matchesSearch = query.isEmpty() || entry.name.lowercase().contains(query)
            val matchesCategory = type != LookupType.CATEGORY || when (selectedCategoryTab) {
                1 -> entry.categoryType == Enums.kCategoryExpense
                2 -> entry.categoryType == Enums.kCategoryIncome
                else -> true
            }
            matchesSearch && matchesCategory
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = screenTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.GENERAL_CANCEL)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.LOOKUPS_NEW_ITEM)
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.SEARCH_HINT),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = stringResource(R.string.TOOLS_SEARCH),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = stringResource(R.string.GENERAL_CANCEL),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Category Segment Filter (All / Expenses / Income)
            if (type == LookupType.CATEGORY) {
                PrimaryTabRow(
                    selectedTabIndex = selectedCategoryTab,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Tab(
                        selected = selectedCategoryTab == 0,
                        onClick = { selectedCategoryTab = 0 },
                        text = { Text(stringResource(R.string.PREFERENCES_SHOW_ALL), fontWeight = if (selectedCategoryTab == 0) FontWeight.Bold else FontWeight.Normal) }
                    )
                    Tab(
                        selected = selectedCategoryTab == 1,
                        onClick = { selectedCategoryTab = 1 },
                        text = { Text(stringResource(R.string.BUDGETS_EXPENSES), fontWeight = if (selectedCategoryTab == 1) FontWeight.Bold else FontWeight.Normal) }
                    )
                    Tab(
                        selected = selectedCategoryTab == 2,
                        onClick = { selectedCategoryTab = 2 },
                        text = { Text(stringResource(R.string.BUDGETS_INCOME), fontWeight = if (selectedCategoryTab == 2) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                ) {
                    items(filteredItems, key = { it.name }) { entry ->
                        val isSubcategory = type == LookupType.CATEGORY && entry.name.contains(":")
                        val displayName = if (isSubcategory) {
                            val parts = entry.name.split(":")
                            parts.drop(1).joinToString(" › ")
                        } else {
                            entry.name
                        }
                        val parentPrefix = if (isSubcategory) {
                            entry.name.substringBefore(":")
                        } else null

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { itemToRename = entry }
                                .padding(
                                    start = 4.dp,
                                    end = 4.dp,
                                    top = 10.dp,
                                    bottom = 10.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isSubcategory) {
                                Icon(
                                    imageVector = Icons.Default.SubdirectoryArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .padding(end = 4.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (!isSubcategory && type == LookupType.CATEGORY) FontWeight.Medium else FontWeight.Normal
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (type == LookupType.CATEGORY) {
                                    val typeLabel = if (entry.categoryType == Enums.kCategoryIncome) {
                                        stringResource(R.string.BUDGETS_INCOME)
                                    } else {
                                        stringResource(R.string.BUDGETS_EXPENSES)
                                    }
                                    val subLabel = if (parentPrefix != null) {
                                        "$parentPrefix • $typeLabel"
                                    } else {
                                        typeLabel
                                    }
                                    Text(
                                        text = subLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Add subcategory button (for categories)
                            if (type == LookupType.CATEGORY) {
                                IconButton(onClick = { parentCategoryForSubcategory = entry }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                                        contentDescription = stringResource(R.string.ADDSUBCATEGORY),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            IconButton(onClick = { itemToRename = entry }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = stringResource(R.string.LOOKUPS_RENAMEITEM),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(onClick = { itemToDelete = entry }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.GENERAL_DELETE),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(80.dp)) // Space for FAB
                    }
                }
            }
        }
    }

    // Add Item Dialog
    if (showAddDialog) {
        LookupAddDialog(
            type = type,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, categoryType ->
                coroutineScope.launch {
                    LookupRepository.addItem(type, name, categoryType)
                    refresh()
                    showAddDialog = false
                }
            }
        )
    }

    // Add Subcategory Dialog
    parentCategoryForSubcategory?.let { parentEntry ->
        LookupAddSubcategoryDialog(
            parentEntry = parentEntry,
            onDismiss = { parentCategoryForSubcategory = null },
            onConfirm = { subcategoryName ->
                coroutineScope.launch {
                    val fullName = "${parentEntry.name}:$subcategoryName"
                    LookupRepository.addItem(LookupType.CATEGORY, fullName, parentEntry.categoryType)
                    refresh()
                    parentCategoryForSubcategory = null
                }
            }
        )
    }

    // Rename Item Dialog
    itemToRename?.let { entry ->
        LookupRenameDialog(
            type = type,
            entry = entry,
            onDismiss = { itemToRename = null },
            onConfirm = { newName, updateEverywhere, categoryType ->
                coroutineScope.launch {
                    LookupRepository.renameItem(type, entry.name, newName, updateEverywhere, categoryType)
                    refresh()
                    itemToRename = null
                }
            }
        )
    }

    // Delete Confirmation Dialog
    itemToDelete?.let { entry ->
        val deleteMessage = if (entry.hasBudget && type == LookupType.CATEGORY) {
            stringResource(R.string.CATEGORY_DELETE_HAS_BUDGET_BODY)
        } else {
            "${stringResource(R.string.GENERAL_DELETE)} '${entry.name}'?"
        }

        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            title = {
                Text(
                    text = stringResource(R.string.GENERAL_DELETE),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = deleteMessage,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            LookupRepository.deleteItem(type, entry.name)
                            refresh()
                            itemToDelete = null
                        }
                    }
                ) {
                    Text(
                        text = stringResource(R.string.GENERAL_DELETE),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text(
                        text = stringResource(R.string.GENERAL_CANCEL),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )
    }
}

@Composable
private fun LookupAddDialog(
    type: LookupType,
    onDismiss: () -> Unit,
    onConfirm: (name: String, categoryType: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedCategoryType by remember { mutableIntStateOf(Enums.kCategoryExpense) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        awaitFrame()
        focusRequester.requestFocus()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = {
            Text(
                text = stringResource(R.string.LOOKUPS_NEW_ITEM),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text(stringResource(R.string.LOOKUPS_NEW_ITEM)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )

                if (type == LookupType.CATEGORY) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.dialog_rename_lookup_category_type),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .selectable(
                                    selected = selectedCategoryType == Enums.kCategoryExpense,
                                    onClick = { selectedCategoryType = Enums.kCategoryExpense },
                                    role = Role.RadioButton
                                )
                                .padding(vertical = 8.dp)
                        ) {
                            RadioButton(
                                selected = selectedCategoryType == Enums.kCategoryExpense,
                                onClick = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.BUDGETS_EXPENSES))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .selectable(
                                    selected = selectedCategoryType == Enums.kCategoryIncome,
                                    onClick = { selectedCategoryType = Enums.kCategoryIncome },
                                    role = Role.RadioButton
                                )
                                .padding(vertical = 8.dp)
                        ) {
                            RadioButton(
                                selected = selectedCategoryType == Enums.kCategoryIncome,
                                onClick = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.BUDGETS_INCOME))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name, selectedCategoryType)
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text(
                    text = stringResource(R.string.GENERAL_OK),
                    color = if (name.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.GENERAL_CANCEL),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    )
}

@Composable
private fun LookupAddSubcategoryDialog(
    parentEntry: LookupEntry,
    onDismiss: () -> Unit,
    onConfirm: (subcategoryName: String) -> Unit
) {
    var subcategoryName by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        awaitFrame()
        focusRequester.requestFocus()
    }

    val typeLabel = if (parentEntry.categoryType == Enums.kCategoryIncome) {
        stringResource(R.string.BUDGETS_INCOME)
    } else {
        stringResource(R.string.BUDGETS_EXPENSES)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = {
            Text(
                text = stringResource(R.string.ADDSUBCATEGORY),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${stringResource(R.string.GENERAL_CATEGORY_TITLE)}: ${parentEntry.name} ($typeLabel)",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                OutlinedTextField(
                    value = subcategoryName,
                    onValueChange = { subcategoryName = it },
                    placeholder = { Text(stringResource(R.string.ADDSUBCATEGORY)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (subcategoryName.isNotBlank()) {
                        onConfirm(subcategoryName.trim())
                    }
                },
                enabled = subcategoryName.isNotBlank()
            ) {
                Text(
                    text = stringResource(R.string.GENERAL_OK),
                    color = if (subcategoryName.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.GENERAL_CANCEL),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    )
}

@Composable
private fun LookupRenameDialog(
    type: LookupType,
    entry: LookupEntry,
    onDismiss: () -> Unit,
    onConfirm: (newName: String, updateEverywhere: Boolean, categoryType: Int?) -> Unit
) {
    var newName by remember { mutableStateOf(entry.name) }
    var updateEverywhere by remember { mutableStateOf(false) }
    var selectedCategoryType by remember { mutableIntStateOf(entry.categoryType) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = {
            Text(
                text = stringResource(R.string.LOOKUPS_RENAMEITEM),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.dialog_rename_lookup_update_scope),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = !updateEverywhere,
                            onClick = { updateEverywhere = false },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 6.dp)
                ) {
                    RadioButton(
                        selected = !updateEverywhere,
                        onClick = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.LOOKUPS_POPUPLIST))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = updateEverywhere,
                            onClick = { updateEverywhere = true },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 6.dp)
                ) {
                    RadioButton(
                        selected = updateEverywhere,
                        onClick = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.LOOKUPS_EVERYWHERE))
                }

                Text(
                    text = stringResource(R.string.BUDGETS_DIALOG_RENAME_LOOKUP_HELPER_TEXT),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 8.dp)
                )

                if (type == LookupType.CATEGORY) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.dialog_rename_lookup_category_type),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .selectable(
                                    selected = selectedCategoryType == Enums.kCategoryExpense,
                                    onClick = { selectedCategoryType = Enums.kCategoryExpense },
                                    role = Role.RadioButton
                                )
                                .padding(vertical = 8.dp)
                        ) {
                            RadioButton(
                                selected = selectedCategoryType == Enums.kCategoryExpense,
                                onClick = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.BUDGETS_EXPENSES))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .selectable(
                                    selected = selectedCategoryType == Enums.kCategoryIncome,
                                    onClick = { selectedCategoryType = Enums.kCategoryIncome },
                                    role = Role.RadioButton
                                )
                                .padding(vertical = 8.dp)
                        ) {
                            RadioButton(
                                selected = selectedCategoryType == Enums.kCategoryIncome,
                                onClick = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.BUDGETS_INCOME))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (newName.isNotBlank()) {
                        val catType = if (type == LookupType.CATEGORY) selectedCategoryType else null
                        onConfirm(newName, updateEverywhere, catType)
                    }
                },
                enabled = newName.isNotBlank()
            ) {
                Text(
                    text = stringResource(R.string.GENERAL_OK),
                    color = if (newName.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.GENERAL_CANCEL),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    )
}
