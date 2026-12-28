package com.example

import android.app.Application
import com.example.data.local.KalimaDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.repository.QuoteRepository

import com.example.notifications.DailyQuoteNotificationHelper

class AppContainer(application: Application) {
    private val database: KalimaDatabase by lazy {
        KalimaDatabase.getInstance(application)
    }

    val quoteRepository: QuoteRepository by lazy {
        QuoteRepository(database.quoteDao())
    }

    val settingsDataStore: SettingsDataStore by lazy {
        SettingsDataStore(application)
    }
}

class KalimaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        DailyQuoteNotificationHelper.createNotificationChannel(this)
    }
}
