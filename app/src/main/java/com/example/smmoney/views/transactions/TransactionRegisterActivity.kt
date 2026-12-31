package com.example.smmoney.views.transactions

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.smmoney.theme.SMMoneyTheme

class TransactionRegisterActivity : ComponentActivity() {
    private val viewModel: TransactionRegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val accountName = intent.getStringExtra("ACCOUNT_NAME")
        val categoryName = intent.getStringExtra("CATEGORY_NAME")
        viewModel.initRegister(accountName = accountName, categoryName = categoryName)

        setContent {
            SMMoneyTheme {
                TransactionRegisterScreen(
                    viewModel = viewModel,
                    onNavigateBack = { finish() },
                    onNavigateToEditTransaction = { txId ->
                        val intent = Intent(this, TransactionEditComposeActivity::class.java).apply {
                            putExtra("TRANSACTION_ID", txId)
                        }
                        startActivity(intent)
                    },
                    onNavigateToCreateTransaction = { acct ->
                        val intent = Intent(this, TransactionEditComposeActivity::class.java).apply {
                            putExtra("DEFAULT_ACCOUNT", acct)
                        }
                        startActivity(intent)
                    },
                    onNavigateToDuplicateTransaction = { txId: Int, overrideDateMillis: Long? ->
                        val intent = Intent(this, TransactionEditComposeActivity::class.java).apply {
                            putExtra("DUPLICATE_FROM_ID", txId)
                            if (overrideDateMillis != null) {
                                putExtra("OVERRIDE_DATE_MILLIS", overrideDateMillis)
                            }
                        }
                        startActivity(intent)
                    }
                )
            }
        }
    }
}
