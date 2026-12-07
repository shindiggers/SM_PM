package com.example.smmoney.views.reports;

import android.os.Bundle;
import androidx.compose.ui.platform.ComposeView;
import com.example.smmoney.R;
import com.example.smmoney.views.PocketMoneyActivity;
import kotlin.Unit;

public class SurplusDeficitActivity extends PocketMoneyActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compose_fullscreen);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        ComposeView composeView = findViewById(R.id.compose_view);
        SurplusDeficitScreenKt.setSurplusDeficitScreenContent(composeView, () -> {
            finish();
            return Unit.INSTANCE;
        });
    }
}
