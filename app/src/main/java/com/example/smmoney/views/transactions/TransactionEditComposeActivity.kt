package com.example.smmoney.views.transactions

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.smmoney.theme.SMMoneyTheme

class TransactionEditComposeActivity : ComponentActivity() {
    private val viewModel: TransactionEditViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val txId = intent.getIntExtra("TRANSACTION_ID", 0)
        val defaultAccount = intent.getStringExtra("DEFAULT_ACCOUNT")
        val duplicateFromId = intent.getIntExtra("DUPLICATE_FROM_ID", 0)
        val overrideDate = if (intent.hasExtra("OVERRIDE_DATE_MILLIS")) intent.getLongExtra("OVERRIDE_DATE_MILLIS", 0L) else null

        viewModel.loadTransaction(
            transactionId = txId,
            defaultAccount = defaultAccount,
            duplicateFromId = duplicateFromId,
            overrideDateMillis = overrideDate
        )

        setContent {
            SMMoneyTheme {
                TransactionEditScreen(
                    viewModel = viewModel,
                    onNavigateBack = { finish() }
                )
            }
        }
    }
}
