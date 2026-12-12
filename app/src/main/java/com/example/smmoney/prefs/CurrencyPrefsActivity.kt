package com.example.smmoney.prefs

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.example.smmoney.misc.PocketMoneyThemes
import com.example.smmoney.views.PocketMoneyActivity
import com.example.smmoney.views.preferences.CurrencyPrefsScreen

class CurrencyPrefsActivity : PocketMoneyActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(PocketMoneyThemes.preferenceScreenTheme())
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        setContent {
            MaterialTheme {
                CurrencyPrefsScreen(
                    activity = this,
                    onBack = { finish() }
                )
            }
        }
    }
}
