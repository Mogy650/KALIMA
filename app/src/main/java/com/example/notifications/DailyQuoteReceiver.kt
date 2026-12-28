package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.KalimaDatabase
import com.example.data.local.SeedQuotes
import com.example.data.local.SettingsDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DailyQuoteReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_SHOW_DAILY_QUOTE) return
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val settings = SettingsDataStore(appContext).settingsFlow.first()
                if (!settings.dailyNotificationEnabled) return@launch

                val dao = KalimaDatabase.getInstance(appContext).quoteDao()
                if (dao.countQuotes() == 0) {
                    dao.insertAll(SeedQuotes.allQuotes)
                }
                val featured = dao.observeFeaturedQuotes().first()
                val all = dao.observeAllQuotes().first()
                val quote = DailyQuoteNotificationHelper.selectQuoteOfTheDay(featured, all)
                if (quote != null) {
                    DailyQuoteNotificationHelper.showDailyQuoteNotification(
                        context = appContext,
                        quote = quote,
                        languageCode = settings.languageCode
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_SHOW_DAILY_QUOTE = "com.kalima.app.ACTION_SHOW_DAILY_QUOTE"
    }
}
