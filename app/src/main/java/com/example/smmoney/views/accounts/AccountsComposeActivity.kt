package com.example.smmoney.views.accounts

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityOptionsCompat
import com.example.smmoney.R
import com.example.smmoney.theme.SMMoneyTheme
import com.example.smmoney.views.budgets.BudgetsActivity
import com.example.smmoney.views.filters.FiltersMainActivity
import com.example.smmoney.views.more.MoreActivity
import com.example.smmoney.views.repeating.RepeatingActivity
import com.example.smmoney.views.reports.ReportsHubActivity
import com.example.smmoney.views.transactions.TransactionEditComposeActivity
import com.example.smmoney.views.transactions.TransactionRegisterActivity

class AccountsComposeActivity : ComponentActivity() {
    private val viewModel: AccountsViewModel by viewModels()

    override fun onResume() {
        super.onResume()
        // Refresh accounts when returning from external activities (such as AccountsEditActivity)
        viewModel.refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SMMoneyTheme {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        AccountsScreen(
                            viewModel = viewModel,
                            onNavigateToAccountRegister = { accountName ->
                                val intent = Intent(this@AccountsComposeActivity, TransactionRegisterActivity::class.java).apply {
                                    putExtra("ACCOUNT_NAME", accountName)
                                }
                                startActivity(intent)
                            },
                            onNavigateToEditAccount = { accountId ->
                                val intent = Intent(this@AccountsComposeActivity, AccountsEditActivity::class.java).apply {
                                    putExtra("ID", accountId)
                                }
                                startActivity(intent)
                            },
                            onNavigateToAllTransactions = {
                                val intent = Intent(this@AccountsComposeActivity, TransactionRegisterActivity::class.java)
                                startActivity(intent)
                            },
                            onNavigateToRepeating = {
                                val intent = Intent(this@AccountsComposeActivity, RepeatingActivity::class.java)
                                startActivity(intent)
                            },
                            onNavigateToFilters = {
                                val intent = Intent(this@AccountsComposeActivity, FiltersMainActivity::class.java)
                                startActivity(intent)
                            },
                            onNavigateToNewTransaction = {
                                val intent = Intent(this@AccountsComposeActivity, TransactionEditComposeActivity::class.java)
                                startActivity(intent)
                            },
                            onNavigateToNewAccount = {
                                val intent = Intent(this@AccountsComposeActivity, AccountsEditActivity::class.java)
                                startActivity(intent)
                            }
                        )
                    }

                    AccountsBottomNav(
                        onTabSelected = { index ->
                            when (index) {
                                1 -> {
                                    val intent = Intent(this@AccountsComposeActivity, BudgetsActivity::class.java)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                    startActivity(
                                        intent,
                                        ActivityOptionsCompat.makeCustomAnimation(
                                            this@AccountsComposeActivity,
                                            R.anim.slide_in_right,
                                            R.anim.slide_out_left
                                        ).toBundle()
                                    )
                                }
                                2 -> {
                                    val intent = Intent(this@AccountsComposeActivity, ReportsHubActivity::class.java)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                    startActivity(
                                        intent,
                                        ActivityOptionsCompat.makeCustomAnimation(
                                            this@AccountsComposeActivity,
                                            R.anim.slide_in_right,
                                            R.anim.slide_out_left
                                        ).toBundle()
                                    )
                                }
                                3 -> {
                                    val intent = Intent(this@AccountsComposeActivity, MoreActivity::class.java)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                    startActivity(
                                        intent,
                                        ActivityOptionsCompat.makeCustomAnimation(
                                            this@AccountsComposeActivity,
                                            R.anim.slide_in_right,
                                            R.anim.slide_out_left
                                        ).toBundle()
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountsBottomNav(
    onTabSelected: (Int) -> Unit
) {
    NavigationBar(modifier = Modifier.fillMaxWidth()) {
        NavigationBarItem(
            selected = true,
            onClick = { onTabSelected(0) },
            icon = { Icon(painterResource(R.drawable.ic_accounts), contentDescription = null) },
            label = { Text(stringResource(R.string.GENERAL_ACCOUNTS)) }
        )
        NavigationBarItem(
            selected = false,
            onClick = { onTabSelected(1) },
            icon = { Icon(painterResource(R.drawable.ic_budgets), contentDescription = null) },
            label = { Text(stringResource(R.string.GENERAL_BUDGETS)) }
        )
        NavigationBarItem(
            selected = false,
            onClick = { onTabSelected(2) },
            icon = { Icon(painterResource(R.drawable.ic_reports), contentDescription = null) },
            label = { Text(stringResource(R.string.GENERAL_REPORTS)) }
        )
        NavigationBarItem(
            selected = false,
            onClick = { onTabSelected(3) },
            icon = { Icon(painterResource(R.drawable.ic_more_horiz), contentDescription = null) },
            label = { Text(stringResource(R.string.GENERAL_MORE)) }
        )
    }
}
