package com.example.smmoney.views.budgets

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.ActivityOptionsCompat
import com.example.smmoney.R
import com.example.smmoney.misc.Enums
import com.example.smmoney.misc.PocketMoneyThemes
import com.example.smmoney.records.FilterClass
import com.example.smmoney.theme.SMMoneyTheme
import com.example.smmoney.views.PocketMoneyActivity
import com.example.smmoney.views.accounts.AccountsActivity
import com.example.smmoney.views.more.MoreActivity
import com.example.smmoney.views.reports.ReportsHubActivity
import com.example.smmoney.views.transactions.TransactionsActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class BudgetsActivity : PocketMoneyActivity() {

    private val viewModel: BudgetViewModel by viewModels()
    private var bottomNav: BottomNavigationView? = null

    private val editLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.loadData()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_budgets)

        supportActionBar?.hide()

        val composeView = findViewById<ComposeView>(R.id.compose_view)
        composeView.setContent {
            SMMoneyTheme {
                BudgetsScreen(
                    viewModel = viewModel,
                    onNavigateToTransactions = { category, periodRange ->
                        val intent = Intent(this, TransactionsActivity::class.java).apply {
                            val filter = FilterClass().apply {
                                this.category = category.category + if (category.includeSubcategories) "%" else ""
                                date = getString(R.string.FILTER_DATES_CUSTOM)
                                dateFrom = periodRange.startDate
                                dateTo = periodRange.endDate
                                filterName = category.category
                                setCustomFilter(true)
                            }
                            putExtra("FROM_BUDGETS", true)
                            val isIncome = category.type == Enums.kCategoryIncome
                            putExtra(
                                "BUDGET_TITLE",
                                getString(if (isIncome) R.string.BUDGET_SUMMARY_ACTUAL_INCOME else R.string.BUDGET_SUMMARY_ACTUAL_EXPENSES)
                            )
                            putExtra("BUDGET_PERIOD", periodRange.formattedRange)
                            putExtra("Filter", filter)
                        }
                        startActivity(intent)
                    },
                    onNavigateToEditBudget = { category ->
                        val intent = Intent(this, BudgetsEditActivity::class.java).apply {
                            if (category != null) {
                                putExtra("Category", category)
                            }
                        }
                        editLauncher.launch(intent)
                    }
                )
            }
        }

        bottomNav = findViewById(R.id.bottom_navigation)
        bottomNav?.apply {
            selectedItemId = R.id.nav_budgets
            setBackgroundColor(PocketMoneyThemes.bottomNavBackgroundColor())
            itemIconTintList = PocketMoneyThemes.bottomNavColorStateList()
            itemTextColor = PocketMoneyThemes.bottomNavColorStateList()
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_accounts -> {
                        val intent = Intent(this@BudgetsActivity, AccountsActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                        startActivity(
                            intent,
                            ActivityOptionsCompat.makeCustomAnimation(
                                this@BudgetsActivity,
                                R.anim.slide_in_left,
                                R.anim.slide_out_right
                            ).toBundle()
                        )
                        true
                    }
                    R.id.nav_reports -> {
                        val intent = Intent(this@BudgetsActivity, ReportsHubActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                        startActivity(
                            intent,
                            ActivityOptionsCompat.makeCustomAnimation(
                                this@BudgetsActivity,
                                R.anim.slide_in_right,
                                R.anim.slide_out_left
                            ).toBundle()
                        )
                        true
                    }
                    R.id.nav_more -> {
                        val intent = Intent(this@BudgetsActivity, MoreActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                        startActivity(
                            intent,
                            ActivityOptionsCompat.makeCustomAnimation(
                                this@BudgetsActivity,
                                R.anim.slide_in_right,
                                R.anim.slide_out_left
                            ).toBundle()
                        )
                        true
                    }
                    else -> item.itemId == R.id.nav_budgets
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        bottomNav?.selectedItemId = R.id.nav_budgets
        viewModel.loadData()
    }
}
