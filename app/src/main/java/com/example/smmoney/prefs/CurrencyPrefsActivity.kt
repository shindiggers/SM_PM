package com.example.smmoney.prefs

import android.os.Bundle
import androidx.activity.compose.setContent
import com.example.smmoney.misc.PocketMoneyThemes
import com.example.smmoney.theme.SMMoneyTheme
import com.example.smmoney.views.PocketMoneyActivity
import com.example.smmoney.views.preferences.CurrencyPrefsScreen

class CurrencyPrefsActivity : PocketMoneyActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(PocketMoneyThemes.preferenceScreenTheme())
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        setContent {
            SMMoneyTheme {
                CurrencyPrefsScreen(
                    activity = this,
                    onBack = { finish() }
                )
            }
        }
    }
}
