package com.example.smmoney.views.transactions

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import com.example.smmoney.theme.expenseOrNegative
import com.example.smmoney.theme.incomeOrPositive
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smmoney.R
import com.example.smmoney.misc.CurrencyExt
import com.example.smmoney.misc.Prefs
import com.example.smmoney.views.preferences.CurrencyPickerBottomSheet
import com.example.smmoney.views.transactions.components.AccountPickerSheet
import com.example.smmoney.views.transactions.components.ClassPickerSheet
import com.example.smmoney.views.transactions.components.ComposeCurrencyKeyboard
import com.example.smmoney.views.transactions.components.FxExchangeBottomSheet
import com.example.smmoney.views.transactions.components.PhotoReceiptStrip
import com.example.smmoney.views.transactions.components.PhotoSourcePickerSheet
import com.example.smmoney.views.transactions.components.PhotoViewerDialog
import com.example.smmoney.views.transactions.components.RepeatingConfigBottomSheet
import com.example.smmoney.views.transactions.components.TransactionFeeBottomSheet
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import java.io.File
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionEditScreen(
    viewModel: TransactionEditViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Focus Requesters for the Fast Speed Flow
    val payeeFocusRequester = remember { FocusRequester() }
    val categoryFocusRequester = remember { FocusRequester() }
    val classFocusRequester = remember { FocusRequester() }
    val idFocusRequester = remember { FocusRequester() }
    val memoFocusRequester = remember { FocusRequester() }

    // Read Display Preferences
    val showTimePref = remember { Prefs.getBooleanPref(Prefs.SHOWTIME, false) }
    val showCategoryPref = remember { Prefs.getBooleanPref(Prefs.EDITTRANSACTION_SHOW_CATEGORY_FIELD, true) }
    val catAbovePayeePref = remember { Prefs.getBooleanPref(Prefs.CAT_ABOVE_PAYEE, false) }
    val showTransferAndPayeePref = remember { Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_TRANSTOANDTO_FIELD, false) }
    val showClassPref = remember { Prefs.getBooleanPref(Prefs.EDITTRANSACTION_SHOW_CLASS_FIELD, true) }
    val showIdPref = remember { Prefs.getBooleanPref(Prefs.EDITTRANSACTION_SHOW_ID_FIELD, true) }
    val showMemoPref = remember { Prefs.getBooleanPref(Prefs.EDITTRANSACTION_SHOW_MEMO_FIELD, true) }
    val showClearedPref = remember { Prefs.getBooleanPref(Prefs.EDITTRANSACTION_SHOW_CLEARED_FIELD, true) }
    val startingFieldPref = remember { Prefs.getStringPref(Prefs.EDITTRANSACTION_STARTING_FIELD) }

    val isKeyboardOpen = WindowInsets.ime.getBottom(androidx.compose.ui.platform.LocalDensity.current) > 0

    var showCurrencyKeyboard by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showAccountPicker by remember { mutableStateOf(false) }
    var showPayeePicker by remember { mutableStateOf(false) }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showClassPicker by remember { mutableStateOf(false) }
    var showIdPicker by remember { mutableStateOf(false) }
    var showDestinationAccountPicker by remember { mutableStateOf(false) }
    var showRepeatingSheet by remember { mutableStateOf(false) }
    var showFxSheet by remember { mutableStateOf(false) }
    var showAllCurrenciesPicker by remember { mutableStateOf(false) }
    var showFeeSheet by remember { mutableStateOf(false) }
    var showPhotoSourceSheet by remember { mutableStateOf(false) }
    var showUnbalancedSplitsDialog by remember { mutableStateOf(false) }
    var viewingPhotoName by remember { mutableStateOf<String?>(null) }
    var tempCameraUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val context = androidx.compose.ui.platform.LocalContext.current

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            try {
                val photoDir = File(context.filesDir, "photos")
                if (!photoDir.exists()) photoDir.mkdirs()
                val fileName = "photo_${System.currentTimeMillis()}.jpg"
                val destFile = File(photoDir, fileName)
                val tempFile = File(context.externalCacheDir, "temp_camera.jpg")
                if (tempFile.exists()) {
                    tempFile.inputStream().use { input ->
                        destFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    viewModel.addPhoto(fileName)
                }
            } catch (_: Exception) {
            }
        }
    }

    // Gallery launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                val photoDir = File(context.filesDir, "photos")
                if (!photoDir.exists()) photoDir.mkdirs()
                val fileName = "gallery_${System.currentTimeMillis()}.jpg"
                val destFile = File(photoDir, fileName)
                context.contentResolver.openInputStream(uri)?.use { input ->
                    destFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                viewModel.addPhoto(fileName)
            } catch (_: Exception) {
            }
        }
    }

    val bottomSheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    val dateFormatter = remember { SimpleDateFormat("dd/MM/yy (EEE)", Locale.getDefault()) }
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onNavigateBack()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Starting focus behavior based on user preferences and new/existing transaction
    LaunchedEffect(uiState.isNewTransaction, uiState.isDuplicatedTransaction) {
        if (uiState.isDuplicatedTransaction) {
            // For duplicated transactions, leave all fields unfocused so user can review the whole transaction
            showCurrencyKeyboard = false
            focusManager.clearFocus()
        } else if (uiState.isNewTransaction) {
            val context = com.example.smmoney.SMMoney.getAppContext()
            when (startingFieldPref) {
                context.getString(R.string.GENERAL_PAYEE) -> {
                    showCurrencyKeyboard = false
                    payeeFocusRequester.requestFocus()
                }
                context.getString(R.string.GENERAL_CATEGORY) -> {
                    showCurrencyKeyboard = false
                    categoryFocusRequester.requestFocus()
                }
                context.getString(R.string.GENERAL_NONE) -> {
                    showCurrencyKeyboard = false
                }
                else -> {
                    // Default to Amount (brings up custom currency keypad)
                    showCurrencyKeyboard = true
                }
            }
        } else {
            showCurrencyKeyboard = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.isNewTransaction) {
                            when (uiState.typeTab) {
                                TransactionTypeTab.EXPENSE -> stringResource(R.string.GENERAL_WITHDRAWAL)
                                TransactionTypeTab.INCOME -> stringResource(R.string.GENERAL_DEPOSIT)
                                TransactionTypeTab.TRANSFER -> stringResource(R.string.GENERAL_TRANSFER)
                            }
                        } else {
                            stringResource(R.string.EDIT_TRANSACTION_TITLE)
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (uiState.isSplit && kotlin.math.abs(uiState.unallocatedSplitAmount) > 0.005) {
                                showUnbalancedSplitsDialog = true
                            } else {
                                viewModel.saveTransaction()
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Save",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showCurrencyKeyboard) {
                ComposeCurrencyKeyboard(
                    quickCurrencies = uiState.quickCurrencies,
                    selectedCurrency = uiState.foreignCurrency,
                    onQuickCurrencySelected = { curr ->
                        viewModel.setQuickCurrency(curr)
                    },
                    onOpenAllCurrencies = {
                        showAllCurrenciesPicker = true
                    },
                    onOpenFxDetails = {
                        showFxSheet = true
                    },
                    onDigitPressed = { digit ->
                        viewModel.onDigitEntered(digit)
                    },
                    onBackspacePressed = {
                        viewModel.onBackspace()
                    },
                    onClearPressed = {
                        viewModel.onClearAmount()
                    },
                    onDonePressed = {
                        showCurrencyKeyboard = false
                        if (uiState.accountName.isBlank()) {
                            showAccountPicker = true
                        } else {
                            payeeFocusRequester.requestFocus()
                        }
                    },
                    onDismiss = {
                        showCurrencyKeyboard = false
                    }
                )
            }
        }
    ) { paddingValues ->
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // 1. Transaction Type Selector Tabs (Withdraw / Deposit / Transfer)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TransactionTypeTab.entries.forEach { tab ->
                    val isSelected = uiState.typeTab == tab
                    val label = when (tab) {
                        TransactionTypeTab.EXPENSE -> "Withdraw"
                        TransactionTypeTab.INCOME -> "Deposit"
                        TransactionTypeTab.TRANSFER -> "Transfer"
                    }
                    Button(
                        onClick = { viewModel.setTypeTab(tab) },
                        modifier = Modifier.weight(1f),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            maxLines = 1,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Date, Time & Repeating Icon on the same row!
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Date & Time clickable chips
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Date Chip
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { showDatePicker = true }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = dateFormatter.format(uiState.date.time),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        // Time Chip (Visible only when showTimePref is enabled)
                        if (showTimePref) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { showTimePicker = true }
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = timeFormatter.format(uiState.date.time),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Repeating Button right on the date line
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { showRepeatingSheet = true }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = "Repeating Schedule",
                            tint = if (uiState.repeatingConfig.isRepeating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (uiState.repeatingConfig.isRepeating) "Repeating" else "Rep/Inst.",
                            fontSize = 12.sp,
                            fontWeight = if (uiState.repeatingConfig.isRepeating) FontWeight.Bold else FontWeight.Normal,
                            color = if (uiState.repeatingConfig.isRepeating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Amount Row with Currency & Inline FX Indicator
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (showCurrencyKeyboard) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                border = if (showCurrencyKeyboard) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        showCurrencyKeyboard = true
                    }
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = stringResource(R.string.GENERAL_AMOUNT),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // The currency symbol displayed in the primary box is the transaction's selected currency
                        val activeCurrency = if (uiState.isMultiCurrencyActive) uiState.foreignCurrency else uiState.accountCurrency
                        val activeCurrSymbol = java.util.Currency.getInstance(activeCurrency)?.symbol ?: activeCurrency
                        val amountDisplay = if (uiState.amountInput.isEmpty()) "$activeCurrSymbol " else "$activeCurrSymbol ${uiState.amountInput}"
                        val amountTextColor = when (uiState.typeTab) {
                            TransactionTypeTab.INCOME -> MaterialTheme.colorScheme.incomeOrPositive
                            TransactionTypeTab.EXPENSE -> MaterialTheme.colorScheme.expenseOrNegative
                            TransactionTypeTab.TRANSFER -> MaterialTheme.colorScheme.onSurface
                        }

                        // Blinking cursor when custom currency keypad has focus
                        val infiniteTransition = rememberInfiniteTransition(label = "AmountCursorBlink")
                        val cursorAlpha by infiniteTransition.animateFloat(
                            initialValue = 1f,
                            targetValue = 0f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 500),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "CursorAlpha"
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = amountDisplay,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = amountTextColor
                            )
                            if (showCurrencyKeyboard) {
                                Spacer(modifier = Modifier.width(2.dp))
                                Box(
                                    modifier = Modifier
                                        .width(2.5.dp)
                                        .height(28.dp)
                                        .background(amountTextColor.copy(alpha = cursorAlpha))
                                )
                            }
                        }

                        // If foreign currency is active, show the converted account currency on the right!
                        if (uiState.isMultiCurrencyActive) {
                            val accountCurrSymbol = java.util.Currency.getInstance(uiState.accountCurrency)?.symbol ?: uiState.accountCurrency
                            val convertedAccountAmount = uiState.totalAmount * uiState.exchangeRate
                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.clickable { showFxSheet = true }
                            ) {
                                Text(
                                    text = "$accountCurrSymbol ${String.format(Locale.US, "%.2f", convertedAccountAmount)}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = amountTextColor
                                )
                                Text(
                                    text = "Rate: ${String.format(Locale.US, "%.4f", uiState.exchangeRate)}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Account Picker Row
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showAccountPicker = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.GENERAL_ACCOUNT), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = uiState.accountName.ifEmpty { "Select Account" },
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Transfer Destination Account (if Transfer)
            if (uiState.typeTab == TransactionTypeTab.TRANSFER) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDestinationAccountPicker = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("To Account", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = uiState.destinationAccountName.ifEmpty { "Select Destination Account" },
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Define Payee Composable section
            val payeeComposable: @Composable () -> Unit = {
                if (uiState.typeTab != TransactionTypeTab.TRANSFER || showTransferAndPayeePref) {
                    var isPayeeFocused by remember { mutableStateOf(false) }
                    var isPayeeMenuExpanded by remember { mutableStateOf(false) }

                    LaunchedEffect(uiState.payeeSuggestions, isPayeeFocused, isKeyboardOpen) {
                        if (isPayeeFocused && uiState.payeeSuggestions.isNotEmpty() && isKeyboardOpen) {
                            isPayeeMenuExpanded = true
                        } else if (!isKeyboardOpen) {
                            isPayeeMenuExpanded = false
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = isPayeeMenuExpanded && isPayeeFocused && uiState.payeeSuggestions.isNotEmpty() && isKeyboardOpen,
                        onExpandedChange = { isPayeeMenuExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = uiState.payee,
                            onValueChange = {
                                viewModel.onPayeeChanged(it)
                                isPayeeMenuExpanded = true
                            },
                            label = { Text(stringResource(R.string.GENERAL_PAYEE)) },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.GENERAL_PAYEE),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            },
                            singleLine = true,
                            trailingIcon = {
                                IconButton(onClick = { showPayeePicker = true }) {
                                    Icon(
                                        imageVector = Icons.Default.ExpandMore,
                                        contentDescription = "Pick Payee from Full List",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = if (uiState.isNewTransaction) ImeAction.Next else ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = {
                                    isPayeeMenuExpanded = false
                                    if (catAbovePayeePref) {
                                        if (showClassPref) classFocusRequester.requestFocus()
                                        else if (showIdPref) idFocusRequester.requestFocus()
                                        else if (showMemoPref) memoFocusRequester.requestFocus()
                                        else focusManager.clearFocus()
                                    } else {
                                        if (uiState.isSplit) {
                                            if (showClassPref) classFocusRequester.requestFocus()
                                            else if (showIdPref) idFocusRequester.requestFocus()
                                            else if (showMemoPref) memoFocusRequester.requestFocus()
                                            else focusManager.clearFocus()
                                        } else if (showCategoryPref) {
                                            categoryFocusRequester.requestFocus()
                                        } else if (showClassPref) {
                                            classFocusRequester.requestFocus()
                                        } else if (showIdPref) {
                                            idFocusRequester.requestFocus()
                                        } else if (showMemoPref) {
                                            memoFocusRequester.requestFocus()
                                        } else {
                                            focusManager.clearFocus()
                                        }
                                    }
                                },
                                onDone = {
                                    isPayeeMenuExpanded = false
                                    focusManager.clearFocus()
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                                .focusRequester(payeeFocusRequester)
                                .onFocusChanged {
                                    isPayeeFocused = it.isFocused
                                    if (it.isFocused) {
                                        showCurrencyKeyboard = false
                                        isPayeeMenuExpanded = true
                                    }
                                }
                        )

                        ExposedDropdownMenu(
                            expanded = isPayeeMenuExpanded && isPayeeFocused && uiState.payeeSuggestions.isNotEmpty() && isKeyboardOpen,
                            onDismissRequest = { isPayeeMenuExpanded = false },
                            modifier = Modifier.heightIn(max = 200.dp)
                        ) {
                            uiState.payeeSuggestions.take(6).forEach { candidate ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = candidate,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                    },
                                    onClick = {
                                        viewModel.onPayeeChanged(candidate)
                                        isPayeeMenuExpanded = false
                                        if (uiState.isNewTransaction) {
                                            if (catAbovePayeePref) {
                                                if (showClassPref) classFocusRequester.requestFocus()
                                                else if (showIdPref) idFocusRequester.requestFocus()
                                                else if (showMemoPref) memoFocusRequester.requestFocus()
                                                else focusManager.clearFocus()
                                            } else {
                                                if (uiState.isSplit) {
                                                    if (showClassPref) classFocusRequester.requestFocus()
                                                    else if (showIdPref) idFocusRequester.requestFocus()
                                                    else if (showMemoPref) memoFocusRequester.requestFocus()
                                                    else focusManager.clearFocus()
                                                } else if (showCategoryPref) {
                                                    categoryFocusRequester.requestFocus()
                                                } else if (showClassPref) {
                                                    classFocusRequester.requestFocus()
                                                } else if (showIdPref) {
                                                    idFocusRequester.requestFocus()
                                                } else if (showMemoPref) {
                                                    memoFocusRequester.requestFocus()
                                                } else {
                                                    focusManager.clearFocus()
                                                }
                                            }
                                        } else {
                                            focusManager.clearFocus()
                                        }
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            // Define Category Composable section
            val categoryComposable: @Composable () -> Unit = {
                if (uiState.typeTab != TransactionTypeTab.TRANSFER && (showCategoryPref || uiState.isSplit)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.GENERAL_CATEGORY),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Match Total Chip (only shown when splits are active, unbalanced, and at least 2 non-zero splits exist)
                            val nonZeroSplitsCount = uiState.splits.count { (it.amountStr.toDoubleOrNull() ?: 0.0) > 0.0 }
                            val isUnbalanced = kotlin.math.abs(uiState.unallocatedSplitAmount) > 0.005
                            if (uiState.isSplit && isUnbalanced && nonZeroSplitsCount >= 2) {
                                Surface(
                                    onClick = { viewModel.updateTotalToMatchSplits() },
                                    shape = RoundedCornerShape(4.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.padding(end = 6.dp)
                                ) {
                                    Text(
                                        text = "Match Total (${CurrencyExt.amountAsCurrency(uiState.splitsTotal, uiState.accountCurrency)})",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // +Fee chip
                            Surface(
                                onClick = { showFeeSheet = true },
                                shape = RoundedCornerShape(4.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Text(
                                    text = "+Fee",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }

                            // Inline Split Toggle Pill
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { viewModel.setSplitMode(!uiState.isSplit) }
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = uiState.isSplit,
                                    onCheckedChange = { viewModel.setSplitMode(it) },
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = "Split",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (uiState.isSplit) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Single Category Input with Floating Overlay and Full Picklist Dropdown
                    if (!uiState.isSplit) {
                        var isCategoryFocused by remember { mutableStateOf(false) }
                        var isCategoryMenuExpanded by remember { mutableStateOf(false) }

                        LaunchedEffect(uiState.categorySuggestions, isCategoryFocused, isKeyboardOpen) {
                            if (isCategoryFocused && uiState.categorySuggestions.isNotEmpty() && isKeyboardOpen) {
                                isCategoryMenuExpanded = true
                            } else if (!isKeyboardOpen) {
                                isCategoryMenuExpanded = false
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = isCategoryMenuExpanded && isCategoryFocused && uiState.categorySuggestions.isNotEmpty() && isKeyboardOpen,
                            onExpandedChange = { isCategoryMenuExpanded = it },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = uiState.category,
                                onValueChange = {
                                    viewModel.onCategoryChanged(it)
                                    isCategoryMenuExpanded = true
                                },
                                label = { Text("Category") },
                                placeholder = {
                                    Text(
                                        text = "Category",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                },
                                singleLine = true,
                                trailingIcon = {
                                    IconButton(onClick = { showCategoryPicker = true }) {
                                        Icon(
                                            imageVector = Icons.Default.ExpandMore,
                                            contentDescription = "Pick Category from Full List",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                },
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = if (uiState.isNewTransaction) ImeAction.Next else ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = {
                                        isCategoryMenuExpanded = false
                                        if (catAbovePayeePref) {
                                            payeeFocusRequester.requestFocus()
                                        } else {
                                            if (showClassPref) classFocusRequester.requestFocus()
                                            else if (showIdPref) idFocusRequester.requestFocus()
                                            else if (showMemoPref) memoFocusRequester.requestFocus()
                                            else focusManager.clearFocus()
                                        }
                                    },
                                    onDone = {
                                        isCategoryMenuExpanded = false
                                        focusManager.clearFocus()
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                                    .focusRequester(categoryFocusRequester)
                                    .onFocusChanged {
                                        isCategoryFocused = it.isFocused
                                        if (it.isFocused) {
                                            showCurrencyKeyboard = false
                                            isCategoryMenuExpanded = true
                                        }
                                    }
                            )

                            // Floating Dropdown Overlay for Category
                            ExposedDropdownMenu(
                                expanded = isCategoryMenuExpanded && isCategoryFocused && uiState.categorySuggestions.isNotEmpty() && isKeyboardOpen,
                                onDismissRequest = { isCategoryMenuExpanded = false },
                                modifier = Modifier.heightIn(max = 220.dp)
                            ) {
                                uiState.categorySuggestions.take(6).forEach { catOption ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = catOption,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Medium
                                            )
                                        },
                                        onClick = {
                                            viewModel.onCategoryChanged(catOption)
                                            isCategoryMenuExpanded = false
                                            if (uiState.isNewTransaction) {
                                                if (catAbovePayeePref) {
                                                    payeeFocusRequester.requestFocus()
                                                } else {
                                                    if (showClassPref) classFocusRequester.requestFocus()
                                                    else if (showIdPref) idFocusRequester.requestFocus()
                                                    else if (showMemoPref) memoFocusRequester.requestFocus()
                                                    else focusManager.clearFocus()
                                                }
                                            } else {
                                                focusManager.clearFocus()
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        // Inline Splits Section with Sticky Unallocated Badge
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val unalloc = uiState.unallocatedSplitAmount
                                    val isBalanced = kotlin.math.abs(unalloc) < 0.005
                                    Text(
                                        text = if (isBalanced) "Splits Balanced ✓" else "Remaining: ${CurrencyExt.amountAsCurrency(unalloc, uiState.accountCurrency)}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isBalanced) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                    )

                                    TextButton(onClick = { viewModel.addSplitItem() }) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Add Split", fontSize = 12.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                uiState.splits.forEachIndexed { index, split ->
                                    var isSplitCatFocused by remember { mutableStateOf(false) }
                                    var splitCatQuery by remember(split.category) { mutableStateOf(split.category) }
                                    var splitCatSuggestions by remember { mutableStateOf<List<String>>(emptyList()) }

                                    LaunchedEffect(splitCatQuery, isSplitCatFocused) {
                                        if (isSplitCatFocused) {
                                            splitCatSuggestions = com.example.smmoney.repositories.TransactionRepository.getCategorySuggestions(
                                                splitCatQuery,
                                                uiState.payee
                                            ).take(6)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        var isSplitMenuExpanded by remember { mutableStateOf(false) }

                                        LaunchedEffect(splitCatSuggestions, isSplitCatFocused, isKeyboardOpen) {
                                            if (isSplitCatFocused && splitCatSuggestions.isNotEmpty() && isKeyboardOpen) {
                                                isSplitMenuExpanded = true
                                            } else if (!isKeyboardOpen) {
                                                isSplitMenuExpanded = false
                                            }
                                        }

                                        ExposedDropdownMenuBox(
                                            expanded = isSplitMenuExpanded && isSplitCatFocused && splitCatSuggestions.isNotEmpty() && isKeyboardOpen,
                                            onExpandedChange = { isSplitMenuExpanded = it },
                                            modifier = Modifier.weight(1.2f)
                                        ) {
                                            OutlinedTextField(
                                                value = split.category,
                                                onValueChange = {
                                                    splitCatQuery = it
                                                    viewModel.updateSplitItem(index, split.copy(category = it))
                                                    isSplitMenuExpanded = true
                                                },
                                                placeholder = {
                                                    Text(
                                                        text = "Category",
                                                        fontSize = 12.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                                    )
                                                },
                                                singleLine = true,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                                                    .onFocusChanged {
                                                        isSplitCatFocused = it.isFocused
                                                        if (it.isFocused) {
                                                            showCurrencyKeyboard = false
                                                            isSplitMenuExpanded = true
                                                        }
                                                    }
                                            )

                                            ExposedDropdownMenu(
                                                expanded = isSplitMenuExpanded && isSplitCatFocused && splitCatSuggestions.isNotEmpty() && isKeyboardOpen,
                                                onDismissRequest = { isSplitMenuExpanded = false },
                                                modifier = Modifier.heightIn(max = 200.dp)
                                            ) {
                                                splitCatSuggestions.forEach { catOption ->
                                                    DropdownMenuItem(
                                                        text = { Text(catOption, style = MaterialTheme.typography.bodyMedium) },
                                                        onClick = {
                                                            viewModel.updateSplitItem(index, split.copy(category = catOption))
                                                            isSplitMenuExpanded = false
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        OutlinedTextField(
                                            value = split.amountStr,
                                            onValueChange = { viewModel.updateSplitItem(index, split.copy(amountStr = it)) },
                                            placeholder = {
                                                Text(
                                                    text = "0.00",
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                                )
                                            },
                                            singleLine = true,
                                            modifier = Modifier.weight(0.8f)
                                        )
                                        IconButton(
                                            onClick = { viewModel.removeSplitItem(index) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "Remove Split", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            // Render Payee and Category in the order chosen by the user in preferences
            if (catAbovePayeePref) {
                categoryComposable()
                payeeComposable()
            } else {
                payeeComposable()
                categoryComposable()
            }

            // 7. Class Input Field with Dropdown Candidate Overlay & Picklist
            if (showClassPref) {
                var isClassFocused by remember { mutableStateOf(false) }
                var isClassMenuExpanded by remember { mutableStateOf(false) }

                LaunchedEffect(uiState.classSuggestions, isClassFocused, isKeyboardOpen) {
                    if (isClassFocused && uiState.classSuggestions.isNotEmpty() && isKeyboardOpen) {
                        isClassMenuExpanded = true
                    } else if (!isKeyboardOpen) {
                        isClassMenuExpanded = false
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = isClassMenuExpanded && isClassFocused && uiState.classSuggestions.isNotEmpty() && isKeyboardOpen,
                    onExpandedChange = { isClassMenuExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = uiState.className,
                        onValueChange = {
                            viewModel.onClassNameChanged(it)
                            isClassMenuExpanded = true
                        },
                        label = { Text(stringResource(R.string.GENERAL_CLASS)) },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.GENERAL_CLASS),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(onClick = { showClassPicker = true }) {
                                Icon(
                                    imageVector = Icons.Default.ExpandMore,
                                    contentDescription = "Pick Class from Full List",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = if (uiState.isNewTransaction) ImeAction.Next else ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = {
                                isClassMenuExpanded = false
                                if (showIdPref) idFocusRequester.requestFocus()
                                else if (showMemoPref) memoFocusRequester.requestFocus()
                                else focusManager.clearFocus()
                            },
                            onDone = {
                                isClassMenuExpanded = false
                                focusManager.clearFocus()
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                            .focusRequester(classFocusRequester)
                            .onFocusChanged {
                                isClassFocused = it.isFocused
                                if (it.isFocused) {
                                    showCurrencyKeyboard = false
                                    isClassMenuExpanded = true
                                }
                            }
                    )

                    ExposedDropdownMenu(
                        expanded = isClassMenuExpanded && isClassFocused && uiState.classSuggestions.isNotEmpty() && isKeyboardOpen,
                        onDismissRequest = { isClassMenuExpanded = false },
                        modifier = Modifier.heightIn(max = 200.dp)
                    ) {
                        uiState.classSuggestions.take(6).forEach { candidate ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = candidate,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                },
                                onClick = {
                                    viewModel.onClassNameChanged(candidate)
                                    isClassMenuExpanded = false
                                    if (uiState.isNewTransaction) {
                                        if (showIdPref) idFocusRequester.requestFocus()
                                        else if (showMemoPref) memoFocusRequester.requestFocus()
                                        else focusManager.clearFocus()
                                    } else {
                                        focusManager.clearFocus()
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // 8. ID / Check Number Input Field with Dropdown Candidate Overlay & Picklist
            if (showIdPref) {
                var isIdFocused by remember { mutableStateOf(false) }
                var isIdMenuExpanded by remember { mutableStateOf(false) }

                LaunchedEffect(uiState.idSuggestions, isIdFocused, isKeyboardOpen) {
                    if (isIdFocused && uiState.idSuggestions.isNotEmpty() && isKeyboardOpen) {
                        isIdMenuExpanded = true
                    } else if (!isKeyboardOpen) {
                        isIdMenuExpanded = false
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = isIdMenuExpanded && isIdFocused && uiState.idSuggestions.isNotEmpty() && isKeyboardOpen,
                    onExpandedChange = { isIdMenuExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = uiState.checkNumber,
                        onValueChange = {
                            viewModel.onCheckNumberChanged(it)
                            isIdMenuExpanded = true
                        },
                        label = { Text(stringResource(R.string.GENERAL_ID)) },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.GENERAL_ID),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        },
                        singleLine = true,
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // "Next #" quick chip
                                Surface(
                                    onClick = {
                                        viewModel.applyNextCheckNumber()
                                    },
                                    shape = RoundedCornerShape(4.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.padding(end = 4.dp)
                                ) {
                                    Text(
                                        text = "Next #",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(onClick = { showIdPicker = true }) {
                                    Icon(
                                        imageVector = Icons.Default.ExpandMore,
                                        contentDescription = "Pick ID from Full List",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.None,
                            imeAction = if (uiState.isNewTransaction && showMemoPref) ImeAction.Next else ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = {
                                isIdMenuExpanded = false
                                if (showMemoPref) memoFocusRequester.requestFocus()
                                else focusManager.clearFocus()
                            },
                            onDone = {
                                isIdMenuExpanded = false
                                focusManager.clearFocus()
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                            .focusRequester(idFocusRequester)
                            .onFocusChanged {
                                isIdFocused = it.isFocused
                                if (it.isFocused) {
                                    showCurrencyKeyboard = false
                                    isIdMenuExpanded = true
                                }
                            }
                    )

                    ExposedDropdownMenu(
                        expanded = isIdMenuExpanded && isIdFocused && uiState.idSuggestions.isNotEmpty() && isKeyboardOpen,
                        onDismissRequest = { isIdMenuExpanded = false },
                        modifier = Modifier.heightIn(max = 200.dp)
                    ) {
                        uiState.idSuggestions.take(6).forEach { candidate ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = candidate,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                },
                                onClick = {
                                    viewModel.onCheckNumberChanged(candidate)
                                    isIdMenuExpanded = false
                                    if (uiState.isNewTransaction) {
                                        if (showMemoPref) memoFocusRequester.requestFocus()
                                        else focusManager.clearFocus()
                                    } else {
                                        focusManager.clearFocus()
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // 9. Memo / Note Input Field
            if (showMemoPref) {
                OutlinedTextField(
                    value = uiState.memo,
                    onValueChange = { viewModel.onMemoChanged(it) },
                    label = { Text(stringResource(R.string.GENERAL_NOTE)) },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.GENERAL_NOTE),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            if (uiState.isNewTransaction) {
                                viewModel.saveTransaction()
                            }
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(memoFocusRequester)
                        .onFocusChanged {
                            if (it.isFocused) {
                                showCurrencyKeyboard = false
                            }
                        }
                )

                Spacer(modifier = Modifier.height(14.dp))
            }

            // 10. Cleared Checkbox Row
            if (showClearedPref) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.onClearedToggled(!uiState.isCleared) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = uiState.isCleared,
                            onCheckedChange = { viewModel.onClearedToggled(it) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Cleared / Reconciled",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            } else {
                Spacer(modifier = Modifier.height(10.dp))
            }

            // 11. Receipt Photos Strip
            PhotoReceiptStrip(
                photos = uiState.photos,
                onAddPhotoClick = { showPhotoSourceSheet = true },
                onPhotoClick = { fileName -> viewingPhotoName = fileName },
                onDeletePhoto = { fileName -> viewModel.removePhoto(fileName) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 12. Save Button
            Button(
                onClick = {
                    if (uiState.isSplit && kotlin.math.abs(uiState.unallocatedSplitAmount) > 0.005) {
                        showUnbalancedSplitsDialog = true
                    } else {
                        viewModel.saveTransaction()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.GENERAL_SAVE),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.navigationBarsPadding())
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Modal Pickers & Sheets
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.date.timeInMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val selected = GregorianCalendar().apply { timeInMillis = millis }
                            val newCal = (uiState.date.clone() as GregorianCalendar).apply {
                                set(Calendar.YEAR, selected.get(Calendar.YEAR))
                                set(Calendar.MONTH, selected.get(Calendar.MONTH))
                                set(Calendar.DAY_OF_MONTH, selected.get(Calendar.DAY_OF_MONTH))
                            }
                            viewModel.setDate(newCal)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.GENERAL_DONE))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = uiState.date.get(Calendar.HOUR_OF_DAY),
            initialMinute = uiState.date.get(Calendar.MINUTE),
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.GENERAL_TIME)) },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val newCal = (uiState.date.clone() as GregorianCalendar).apply {
                            set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                            set(Calendar.MINUTE, timePickerState.minute)
                        }
                        viewModel.setDate(newCal)
                        showTimePicker = false
                    }
                ) {
                    Text(stringResource(R.string.GENERAL_DONE))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
            }
        )
    }

    if (showAccountPicker) {
        AccountPickerSheet(
            sheetState = bottomSheetState,
            selectedAccountName = uiState.accountName,
            onDismissRequest = {
                showAccountPicker = false
                payeeFocusRequester.requestFocus()
            },
            onAccountSelected = { acct ->
                viewModel.setAccount(acct)
                showAccountPicker = false
                payeeFocusRequester.requestFocus()
            }
        )
    }

    if (showPayeePicker) {
        com.example.smmoney.views.transactions.components.PayeePickerSheet(
            sheetState = bottomSheetState,
            selectedPayee = uiState.payee,
            onDismissRequest = {
                showPayeePicker = false
                if (uiState.isNewTransaction) {
                    if (uiState.isSplit) memoFocusRequester.requestFocus()
                    else categoryFocusRequester.requestFocus()
                }
            },
            onPayeeSelected = { selected ->
                viewModel.onPayeeChanged(selected)
                showPayeePicker = false
                if (uiState.isNewTransaction) {
                    if (uiState.isSplit) memoFocusRequester.requestFocus()
                    else categoryFocusRequester.requestFocus()
                } else {
                    focusManager.clearFocus()
                }
            }
        )
    }

    if (showCategoryPicker) {
        com.example.smmoney.views.transactions.components.CategoryPickerSheet(
            sheetState = bottomSheetState,
            selectedCategory = uiState.category,
            payee = uiState.payee,
            onDismissRequest = {
                showCategoryPicker = false
                if (uiState.isNewTransaction) {
                    memoFocusRequester.requestFocus()
                }
            },
            onCategorySelected = { selected ->
                viewModel.onCategoryChanged(selected)
                showCategoryPicker = false
                if (uiState.isNewTransaction) {
                    if (showClassPref) classFocusRequester.requestFocus()
                    else if (showIdPref) idFocusRequester.requestFocus()
                    else if (showMemoPref) memoFocusRequester.requestFocus()
                    else focusManager.clearFocus()
                } else {
                    focusManager.clearFocus()
                }
            }
        )
    }

    if (showClassPicker) {
        ClassPickerSheet(
            sheetState = bottomSheetState,
            selectedClass = uiState.className,
            onDismissRequest = {
                showClassPicker = false
                if (uiState.isNewTransaction) {
                    if (showIdPref) idFocusRequester.requestFocus()
                    else if (showMemoPref) memoFocusRequester.requestFocus()
                    else focusManager.clearFocus()
                }
            },
            onClassSelected = { selected ->
                viewModel.onClassNameChanged(selected)
                showClassPicker = false
                if (uiState.isNewTransaction) {
                    if (showIdPref) idFocusRequester.requestFocus()
                    else if (showMemoPref) memoFocusRequester.requestFocus()
                    else focusManager.clearFocus()
                } else {
                    focusManager.clearFocus()
                }
            }
        )
    }

    if (showIdPicker) {
        com.example.smmoney.views.transactions.components.IdPickerSheet(
            sheetState = bottomSheetState,
            selectedId = uiState.checkNumber,
            onDismissRequest = {
                showIdPicker = false
                if (uiState.isNewTransaction) {
                    if (showMemoPref) memoFocusRequester.requestFocus()
                    else focusManager.clearFocus()
                }
            },
            onIdSelected = { selected ->
                viewModel.onCheckNumberChanged(selected)
                showIdPicker = false
                if (uiState.isNewTransaction) {
                    if (showMemoPref) memoFocusRequester.requestFocus()
                    else focusManager.clearFocus()
                } else {
                    focusManager.clearFocus()
                }
            }
        )
    }

    if (showDestinationAccountPicker) {
        AccountPickerSheet(
            sheetState = bottomSheetState,
            selectedAccountName = uiState.destinationAccountName,
            excludeAccountName = uiState.accountName,
            onDismissRequest = { showDestinationAccountPicker = false },
            onAccountSelected = { acct ->
                viewModel.setDestinationAccount(acct)
            }
        )
    }

    if (showRepeatingSheet) {
        RepeatingConfigBottomSheet(
            sheetState = bottomSheetState,
            initialConfig = uiState.repeatingConfig,
            baseDate = uiState.date,
            onDismissRequest = { showRepeatingSheet = false },
            onSaveConfig = { config ->
                viewModel.setRepeatingConfig(config)
            },
            onRemoveRepeat = {
                viewModel.setRepeatingConfig(com.example.smmoney.views.transactions.components.RepeatingConfig(isRepeating = false))
            }
        )
    }

    if (showFxSheet) {
        FxExchangeBottomSheet(
            sheetState = bottomSheetState,
            initialForeignAmount = uiState.totalAmount,
            initialExchangeRate = uiState.exchangeRate,
            foreignCurrency = uiState.foreignCurrency,
            accountCurrency = uiState.accountCurrency,
            onDismissRequest = { showFxSheet = false },
            onApplyFx = { rate, accountAmount ->
                viewModel.setFxDetails(rate, accountAmount)
            }
        )
    }

    if (showAllCurrenciesPicker) {
        CurrencyPickerBottomSheet(
            selectedCurrencyCode = uiState.foreignCurrency,
            onDismissRequest = { showAllCurrenciesPicker = false },
            onCurrencySelected = { currencyCode, _ ->
                showAllCurrenciesPicker = false
                viewModel.setQuickCurrency(currencyCode)
            }
        )
    }

    if (showFeeSheet) {
        TransactionFeeBottomSheet(
            sheetState = bottomSheetState,
            accountCurrency = uiState.accountCurrency,
            baseTransactionAmount = uiState.totalAmount,
            defaultFeeAmount = uiState.accountDefaultFee,
            isAccountDefaultPercent = uiState.isAccountFeePercent,
            onDismissRequest = { showFeeSheet = false },
            onApplyFee = { feeAmount, memoDesc ->
                viewModel.applyFeeSplit(feeAmount, memoDesc)
            }
        )
    }

    if (showPhotoSourceSheet) {
        PhotoSourcePickerSheet(
            sheetState = bottomSheetState,
            onDismissRequest = { showPhotoSourceSheet = false },
            onPickCamera = {
                showPhotoSourceSheet = false
                try {
                    val tempFile = File(context.externalCacheDir, "temp_camera.jpg")
                    if (tempFile.exists()) tempFile.delete()
                    val uri = FileProvider.getUriForFile(context, "com.example.fileprovider", tempFile)
                    tempCameraUri = uri
                    cameraLauncher.launch(uri)
                } catch (_: Exception) {
                }
            },
            onPickGallery = {
                showPhotoSourceSheet = false
                galleryLauncher.launch("image/*")
            }
        )
    }

    viewingPhotoName?.let { photoFileName ->
        PhotoViewerDialog(
            fileName = photoFileName,
            onDismissRequest = { viewingPhotoName = null },
            onDeletePhoto = { fileName ->
                viewModel.removePhoto(fileName)
                viewingPhotoName = null
            }
        )
    }

    // Unbalanced Splits Protection Guardrail
    if (showUnbalancedSplitsDialog) {
        val splitsSum = uiState.splitsTotal
        val transTotal = uiState.totalAmount
        val diff = uiState.unallocatedSplitAmount

        AlertDialog(
            onDismissRequest = { showUnbalancedSplitsDialog = false },
            title = {
                Text(
                    text = "Splits Do Not Balance",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "The sum of your splits (${CurrencyExt.amountAsCurrency(splitsSum, uiState.accountCurrency)}) does not match the transaction total (${CurrencyExt.amountAsCurrency(transTotal, uiState.accountCurrency)}).\n\nDifference: ${CurrencyExt.amountAsCurrency(diff, uiState.accountCurrency)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Would you like to update the transaction total to match the splits, or return to edit the split amounts?",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showUnbalancedSplitsDialog = false
                        viewModel.updateTotalToMatchSplits()
                        viewModel.saveTransaction()
                    }
                ) {
                    Text(
                        text = "Update Total & Save (${CurrencyExt.amountAsCurrency(splitsSum, uiState.accountCurrency)})",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnbalancedSplitsDialog = false }) {
                    Text("Return & Edit Splits")
                }
            }
        )
    }
}
