package com.example.smmoney.views.datatransfers

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.smmoney.R
import com.example.smmoney.SMMoney
import com.example.smmoney.importexport.ImportExportQIF
import com.example.smmoney.misc.Prefs

@Composable
fun QifOptionsScreen(
    onNavigateBack: () -> Unit
) {
    val context = SMMoney.getAppContext()
    val defaultLabel = context.getString(R.string.GENERAL_DEFAULT)

    var dateFormat by remember {
        mutableStateOf(Prefs.getStringPref(Prefs.QIF_DATEFORMAT).ifEmpty { defaultLabel })
    }
    var dateSeparator by remember {
        mutableStateOf(Prefs.getStringPref(Prefs.QIF_DATESEPARATOR).ifEmpty { defaultLabel })
    }
    var numberFormat by remember {
        mutableStateOf(Prefs.getStringPref(Prefs.QIF_NUMBERFORMAT).ifEmpty { defaultLabel })
    }

    var markAllCleared by remember {
        mutableStateOf(Prefs.getBooleanPref(Prefs.QIF_MARKALLCLEARED))
    }
    var allowDuplicates by remember {
        mutableStateOf(Prefs.getBooleanPref(Prefs.QIF_IMPORT_DUPS))
    }
    var wipeOnRestore by remember {
        mutableStateOf(Prefs.getBooleanPref(Prefs.QIF_IMPORT_BUDGETS))
    }
    var separateFileEachAccount by remember {
        mutableStateOf(Prefs.getBooleanPref(Prefs.QIF_EXPORT_SEPERATELY))
    }

    var activeDialogOption by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.QIFOPTIONS_TITLE), style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = stringResource(R.string.QIFOPTIONS_FILEFORMAT),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    PreferenceItem(
                        title = stringResource(R.string.QIFOPTIONS_DATEFORMAT),
                        subtitle = dateFormat,
                        onClick = { activeDialogOption = "DATE_FORMAT" }
                    )
                    PreferenceItem(
                        title = stringResource(R.string.QIFOPTIONS_DATESEPARATOR),
                        subtitle = dateSeparator,
                        onClick = { activeDialogOption = "DATE_SEPARATOR" }
                    )
                    PreferenceItem(
                        title = stringResource(R.string.QIFOPTIONS_NUMBERFORMAT),
                        subtitle = numberFormat,
                        onClick = { activeDialogOption = "NUMBER_FORMAT" }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.QIFOPTIONS_IMPORTOPTIONS),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    CheckboxItem(
                        title = stringResource(R.string.QIFOPTIONS_MARKALLCLEARED),
                        subtitle = "Mark every imported transaction as cleared",
                        checked = markAllCleared,
                        onCheckedChange = {
                            markAllCleared = it
                            Prefs.setPref(Prefs.QIF_MARKALLCLEARED, it)
                        }
                    )
                    CheckboxItem(
                        title = "Allow duplicates",
                        subtitle = "Import transactions even if they already exist in the database",
                        checked = allowDuplicates,
                        onCheckedChange = {
                            allowDuplicates = it
                            Prefs.setPref(Prefs.QIF_IMPORT_DUPS, it)
                        }
                    )
                    CheckboxItem(
                        title = "Wipe transactions before import",
                        subtitle = "Caution: Deletes all existing transactions before importing",
                        checked = wipeOnRestore,
                        onCheckedChange = {
                            wipeOnRestore = it
                            Prefs.setPref(Prefs.QIF_IMPORT_BUDGETS, it)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.QIFOPTIONS_EXPORTOPTIONS),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                CheckboxItem(
                    title = stringResource(R.string.QIFOPTIONS_MSMONEYEXPORT),
                    subtitle = "Generates individual QIF files per account (Microsoft Money style)",
                    checked = separateFileEachAccount,
                    onCheckedChange = {
                        separateFileEachAccount = it
                        Prefs.setPref(Prefs.QIF_EXPORT_SEPERATELY, it)
                    }
                )
            }
        }
    }

    when (activeDialogOption) {
        "DATE_FORMAT" -> {
            SingleChoiceDialog(
                title = "Select Date Format",
                options = ImportExportQIF.dateFormats().toList(),
                selectedOption = dateFormat,
                onSelect = {
                    dateFormat = it
                    Prefs.setPref(Prefs.QIF_DATEFORMAT, it)
                    activeDialogOption = null
                },
                onDismiss = { activeDialogOption = null }
            )
        }
        "DATE_SEPARATOR" -> {
            SingleChoiceDialog(
                title = "Select Date Separator",
                options = ImportExportQIF.dateSeparators().toList(),
                selectedOption = dateSeparator,
                onSelect = {
                    dateSeparator = it
                    Prefs.setPref(Prefs.QIF_DATESEPARATOR, it)
                    activeDialogOption = null
                },
                onDismiss = { activeDialogOption = null }
            )
        }
        "NUMBER_FORMAT" -> {
            SingleChoiceDialog(
                title = "Select Number Format",
                options = ImportExportQIF.numberFormats().toList(),
                selectedOption = numberFormat,
                onSelect = {
                    numberFormat = it
                    Prefs.setPref(Prefs.QIF_NUMBERFORMAT, it)
                    activeDialogOption = null
                },
                onDismiss = { activeDialogOption = null }
            )
        }
    }
}

@Composable
private fun PreferenceItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CheckboxItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SingleChoiceDialog(
    title: String,
    options: List<String>,
    selectedOption: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    options.forEach { option ->
                        val isSelected = option == selectedOption
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(option) }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.align(Alignment.End)) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}
