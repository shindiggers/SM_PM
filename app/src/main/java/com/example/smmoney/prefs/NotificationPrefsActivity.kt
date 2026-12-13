package com.example.smmoney.prefs

import android.os.Bundle
import androidx.activity.compose.setContent
import com.example.smmoney.database.TransactionDB
import com.example.smmoney.misc.PocketMoneyThemes
import com.example.smmoney.notifications.NotificationWorkManagerHelper
import com.example.smmoney.theme.SMMoneyTheme
import com.example.smmoney.views.PocketMoneyActivity
import com.example.smmoney.views.preferences.NotificationPrefsScreen

class NotificationPrefsActivity : PocketMoneyActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(PocketMoneyThemes.preferenceScreenTheme())
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        setContent {
            SMMoneyTheme {
                NotificationPrefsScreen(
                    onBack = { finish() }
                )
            }
        }
    }

    override fun finish() {
        super.finish()
        // Reschedule repeating transaction notifications if alert time or settings changed
        Thread { TransactionDB.setupNotifications() }.start()
        // Sync WorkManager periodic tasks with updated preferences
        NotificationWorkManagerHelper.scheduleAllWork(applicationContext)
    }
}
