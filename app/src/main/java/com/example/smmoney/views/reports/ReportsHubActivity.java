package com.example.smmoney.views.reports;

import android.content.Intent;
import android.os.Bundle;

import androidx.compose.ui.platform.ComposeView;
import androidx.core.app.ActivityOptionsCompat;

import com.example.smmoney.R;
import com.example.smmoney.misc.PocketMoneyThemes;
import com.example.smmoney.views.PocketMoneyActivity;
import com.example.smmoney.views.accounts.AccountsActivity;
import com.example.smmoney.views.budgets.BudgetsActivity;
import com.example.smmoney.views.more.MoreActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import kotlin.Unit;

public class ReportsHubActivity extends PocketMoneyActivity {
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports_hub);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        ComposeView composeView = findViewById(R.id.compose_view);
        ReportsHubScreenKt.setReportsHubScreenContent(
                composeView,
                () -> {
                    Intent intent = new Intent(ReportsHubActivity.this, BalanceSheetActivity.class);
                    startActivity(intent);
                    return Unit.INSTANCE;
                },
                () -> {
                    Intent intent = new Intent(ReportsHubActivity.this, SurplusDeficitActivity.class);
                    startActivity(intent);
                    return Unit.INSTANCE;
                }
        );

        this.bottomNav = findViewById(R.id.bottom_navigation);
        this.bottomNav.setSelectedItemId(R.id.nav_reports);
        this.bottomNav.setBackgroundColor(PocketMoneyThemes.bottomNavBackgroundColor());
        this.bottomNav.setItemIconTintList(PocketMoneyThemes.bottomNavColorStateList());
        this.bottomNav.setItemTextColor(PocketMoneyThemes.bottomNavColorStateList());

        this.bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_accounts) {
                Intent intent = new Intent(this, AccountsActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent, ActivityOptionsCompat.makeCustomAnimation(this, R.anim.slide_in_left, R.anim.slide_out_right).toBundle());
                return true;
            } else if (itemId == R.id.nav_budgets) {
                Intent intent = new Intent(this, BudgetsActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent, ActivityOptionsCompat.makeCustomAnimation(this, R.anim.slide_in_left, R.anim.slide_out_right).toBundle());
                return true;
            } else if (itemId == R.id.nav_more) {
                Intent intent = new Intent(this, MoreActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent, ActivityOptionsCompat.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left).toBundle());
                return true;
            }
            return itemId == R.id.nav_reports;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (this.bottomNav != null) {
            this.bottomNav.setSelectedItemId(R.id.nav_reports);
        }
    }
}
