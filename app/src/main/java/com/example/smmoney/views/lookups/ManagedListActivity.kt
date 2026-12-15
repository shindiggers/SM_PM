package com.example.smmoney.views.lookups

import android.os.Bundle
import androidx.activity.compose.setContent
import com.example.smmoney.misc.PocketMoneyThemes
import com.example.smmoney.theme.SMMoneyTheme
import com.example.smmoney.views.PocketMoneyActivity

class ManagedListActivity : PocketMoneyActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(PocketMoneyThemes.preferenceScreenTheme())
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        val typeId = intent.getIntExtra("type", LookupType.CATEGORY.id)
        val lookupType = LookupType.entries.firstOrNull { it.id == typeId } ?: LookupType.CATEGORY

        setContent {
            SMMoneyTheme {
                ManagedListScreen(
                    type = lookupType,
                    onBack = { finish() }
                )
            }
        }
    }
}
