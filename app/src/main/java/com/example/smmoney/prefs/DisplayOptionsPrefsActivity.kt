package com.example.smmoney.prefs

import android.os.Bundle
import androidx.activity.compose.setContent
import com.example.smmoney.misc.PocketMoneyThemes
import com.example.smmoney.theme.SMMoneyTheme
import com.example.smmoney.views.PocketMoneyActivity
import com.example.smmoney.views.preferences.DisplayOptionsPrefsScreen

class DisplayOptionsPrefsActivity : PocketMoneyActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(PocketMoneyThemes.preferenceScreenTheme())
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        setContent {
            SMMoneyTheme {
                DisplayOptionsPrefsScreen(
                    onBack = { finish() }
                )
            }
        }
    }
}
