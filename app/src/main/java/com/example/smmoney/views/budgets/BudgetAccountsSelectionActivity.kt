package com.example.smmoney.views.budgets

import android.os.Bundle
import androidx.activity.compose.setContent
import com.example.smmoney.theme.SMMoneyTheme
import com.example.smmoney.views.PocketMoneyActivity

class BudgetAccountsSelectionActivity : PocketMoneyActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        setContent {
            SMMoneyTheme {
                BudgetScopeSelectionScreen(
                    mode = BudgetScopeMode.ACCOUNTS,
                    onNavigateBack = { finish() }
                )
            }
        }
    }
}
