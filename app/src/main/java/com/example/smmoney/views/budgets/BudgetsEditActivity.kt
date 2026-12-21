package com.example.smmoney.views.budgets

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.content.IntentCompat
import com.example.smmoney.records.CategoryClass
import com.example.smmoney.theme.SMMoneyTheme
import com.example.smmoney.views.PocketMoneyActivity

class BudgetsEditActivity : PocketMoneyActivity() {

    private val viewModel: BudgetEditViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        val category = IntentCompat.getSerializableExtra(intent, "Category", CategoryClass::class.java)
        viewModel.initCategory(category)

        setContent {
            SMMoneyTheme {
                BudgetEditScreen(
                    viewModel = viewModel,
                    onNavigateBack = { finish() }
                )
            }
        }
    }
}
