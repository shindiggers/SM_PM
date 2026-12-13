package com.example.smmoney.views;

import static android.view.KeyEvent.KEYCODE_HOME;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.smmoney.R;
import com.example.smmoney.SMMoney;
import com.example.smmoney.misc.PocketMoneyThemes;
import com.example.smmoney.misc.Prefs;

public abstract class PocketMoneyActivity extends AppCompatActivity {
    private boolean isStartingActivity = false;
    private boolean showPasswordScreen = false;

    private final ActivityResultLauncher<Intent> passwordLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == PasswordActivity.PASSWORD_INCORRECT) {
                    setResult(PasswordActivity.PASSWORD_INCORRECT);
                    finish();
                }
                this.isStartingActivity = false;
            }
    );

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        setTheme(PocketMoneyThemes.currentAppTheme());
        super.onCreate(savedInstanceState);
        
        applySystemBarTheme();

        setResult(0);
        String dontShowPass = null;
        try {
            Bundle extras = getIntent().getExtras();
            if (extras != null) {
                dontShowPass = extras.getString("dontShowPass");
            }
        } catch (Exception e) {
            Log.e(SMMoney.TAG, "Exception in PocketMoneyActivity onCreate getting extras", e);
        }
        if (dontShowPass == null) {
            this.showPasswordScreen = true;
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Prefs.setPref(Prefs.PASSWORD_DELAY_LAST, System.currentTimeMillis());
                String className = PocketMoneyActivity.this.getClass().getSimpleName();
                if (className.equals("AccountsActivity") || className.equals("BudgetsActivity")) {
                    startActivity(new Intent(PocketMoneyActivity.this, PasswordActivity.class));
                }
                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
            }
        });
    }

    protected void onResume() {
        super.onResume();
        applySystemBarTheme();
        if (this.showPasswordScreen) {
            // Don't reset showPasswordScreen until we actually launch successfully
            if (Prefs.hasPassword()) {
                long lastDelayTime = Prefs.getLongPref(Prefs.PASSWORD_DELAY_LAST);
                String delayPref = Prefs.getStringPref(Prefs.PASSWORD_DELAY);
                // Standard logic to check if we actually need a password right now
                if (lastDelayTime + getDelayLongFromDelayPref(delayPref) <= System.currentTimeMillis()) {
                    this.showPasswordScreen = false;
                    this.isStartingActivity = true;
                    Intent intent = new Intent(this, PasswordActivity.class);
                    intent.putExtra("dontShowPass", "");
                    passwordLauncher.launch(intent);
                    return;
                }
            }
            this.showPasswordScreen = false;
        }
    }

    private long getDelayLongFromDelayPref(String theString) {
        if (SMMoney.getAppContext().getString(R.string.GENERAL_NONE).equals(theString)) return 0;
        if (SMMoney.getAppContext().getString(R.string.PASSWORDDELAY1MIN).equals(theString)) return 60000;
        if (SMMoney.getAppContext().getString(R.string.PASSWORDDELAY5MINS).equals(theString)) return 300000;
        if (SMMoney.getAppContext().getString(R.string.PASSWORDDELAY10MINS).equals(theString)) return 600000;
        if (SMMoney.getAppContext().getString(R.string.PASSWORDDELAY15MINS).equals(theString)) return 900000;
        if (SMMoney.getAppContext().getString(R.string.PASSWORDDELAY30MINS).equals(theString)) return 1800000;
        if (SMMoney.getAppContext().getString(R.string.PASSWORDDELAY1HOUR).equals(theString)) return 3600000;
        if (SMMoney.getAppContext().getString(R.string.PASSWORDDELAY2HOURS).equals(theString)) return 7200000;
        if (SMMoney.getAppContext().getString(R.string.PASSWORDDELAY4HOURS).equals(theString)) return 14400000;
        if (SMMoney.getAppContext().getString(R.string.PASSWORDDELAY8HOURS).equals(theString)) return 28800000;
        if (SMMoney.getAppContext().getString(R.string.PASSWORDDELAY24HOURS).equals(theString)) return 86400000;
        return 0;
    }

    protected void onPause() {
        super.onPause();
        Log.d("PMA", "onPause: " + getClass().getSimpleName() + " isStarting=" + isStartingActivity);
        if (!this.isStartingActivity) {
            this.showPasswordScreen = true;
        }
    }

    @SuppressWarnings("EmptyMethod")
    public void finish() {
        super.finish();
    }

    public void startActivity(Intent i) {
        this.showPasswordScreen = false;
        this.isStartingActivity = true;
        i.putExtra("dontShowPass", "");
        super.startActivity(i);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        this.isStartingActivity = false;
    }

    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KEYCODE_HOME) {
            Prefs.setPref(Prefs.PASSWORD_DELAY_LAST, System.currentTimeMillis());
            startActivity(new Intent(this, PasswordActivity.class));
        }
        return super.onKeyDown(keyCode, event);
    }

    @SuppressWarnings("deprecation")
    protected void applySystemBarTheme() {
        boolean isDark = PocketMoneyThemes.isDarkTheme();

        // On Android 15+ (API 35+), edge-to-edge is default and setStatusBarColor/setNavigationBarColor
        // are deprecated. Only set explicit bar colors on older platform versions.
        if (android.os.Build.VERSION.SDK_INT < 35) {
            int statusBarColor = isDark ? 0xFF121212 : PocketMoneyThemes.actionBarColor();
            int navBarColor = isDark ? 0xFF121212 : PocketMoneyThemes.bottomNavBackgroundColor();
            getWindow().setStatusBarColor(statusBarColor);
            getWindow().setNavigationBarColor(navBarColor);
        }

        // WindowInsetsControllerCompat is the modern, non-deprecated Jetpack API across all versions
        androidx.core.view.WindowInsetsControllerCompat insetsController =
                androidx.core.view.WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        insetsController.setAppearanceLightStatusBars(!isDark);
        insetsController.setAppearanceLightNavigationBars(!isDark);
    }
}
