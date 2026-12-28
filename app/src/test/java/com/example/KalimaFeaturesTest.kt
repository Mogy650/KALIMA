package com.example

import android.app.NotificationManager
import android.content.ClipboardManager
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.KalimaDatabase
import com.example.data.local.SeedQuotes
import com.example.data.local.SettingsDataStore
import com.example.data.model.QuoteCategory
import com.example.data.repository.QuoteRepository
import com.example.notifications.DailyQuoteNotificationHelper
import com.example.ui.KalimaViewModel
import com.example.ui.model.DesignerAlign
import com.example.ui.model.DesignerBackground
import com.example.ui.model.DesignerFont
import com.example.ui.theme.InkWhite
import com.example.util.ArabicTextNormalizer
import com.example.util.QuoteActions
import java.util.Calendar
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KalimaFeaturesTest {

    private lateinit var context: Context
    private lateinit var database: KalimaDatabase
    private lateinit var repository: QuoteRepository
    private lateinit var settingsDataStore: SettingsDataStore

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, KalimaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = QuoteRepository(database.quoteDao())
        settingsDataStore = SettingsDataStore(context)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `seed quotes cover all eight categories`() = runBlocking {
        repository.ensureSeeded()
        val all = repository.allQuotes.first()
        assertEquals(SeedQuotes.allQuotes.size, all.size)

        QuoteCategory.entries.forEach { category ->
            val count = repository.quotesByCategory(category.id).first().size
            assertTrue("Category ${category.id} should have quotes", count > 0)
        }
    }

    @Test
    fun `favorites toggle and clear persist in room`() = runBlocking {
        repository.ensureSeeded()
        val sample = repository.allQuotes.first().first()
        assertFalse(sample.isFavorite)

        repository.toggleFavorite(sample)
        val afterAdd = repository.favorites.first()
        assertEquals(1, afterAdd.size)
        assertEquals(sample.id, afterAdd.first().id)

        repository.toggleFavorite(afterAdd.first())
        assertTrue(repository.favorites.first().isEmpty())

        repository.toggleFavorite(sample)
        assertEquals(1, repository.favorites.first().size)

        repository.clearAllFavorites()
        assertTrue(repository.favorites.first().isEmpty())
    }

    @Test
    fun `arabic search matches normalized hamza ta marbuta and diacritics`() = runBlocking {
        repository.ensureSeeded()

        assertTrue(ArabicTextNormalizer.matches("أملٌ لا يَزول", "امل"))
        assertTrue(ArabicTextNormalizer.matches("حياةٌ هادئة", "حياه"))
        assertTrue(ArabicTextNormalizer.matches("الصديق الصادق", "صديق"))

        val resultsForHope = repository.searchQuotes("امل", null).first()
        assertTrue("Expected normalized Arabic match for أمل", resultsForHope.isNotEmpty())

        val resultsForWisdomPeace = repository.searchQuotes("هدوء", "wisdom").first()
        assertTrue(
            "Expected wisdom quotes containing الهدوء",
            resultsForWisdomPeace.isNotEmpty() && resultsForWisdomPeace.all { it.categoryId == "wisdom" }
        )

        val noMatches = repository.searchQuotes("كلمةغيرموجودةابداً123", null).first()
        assertTrue(noMatches.isEmpty())
    }

    @Test
    fun `copy quote stores text in system clipboard`() {
        val sampleText = "الهدوء أرقى أشكال القوة."
        QuoteActions.copyToClipboard(context, sampleText)

        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val copied = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
        assertEquals(sampleText, copied)
    }

    @Test
    fun `daily featured quote rotates deterministically when offset increments`() = runBlocking {
        repository.ensureSeeded()
        val viewModel = KalimaViewModel(repository, settingsDataStore)

        val initialOffset = viewModel.dailyQuoteOffset.value
        assertEquals(0, initialOffset)
        viewModel.nextDailyQuote()
        assertEquals(1, viewModel.dailyQuoteOffset.value)

        val featured = repository.featuredQuotes.first()
        assertTrue("Expected featured quotes for daily rotation", featured.size >= 2)
    }

    @Test
    fun `settings datastore persists theme language and watermark preferences`() = runBlocking {
        settingsDataStore.setDarkMode(false)
        settingsDataStore.setLanguage("en")
        settingsDataStore.setShowWatermark(false)

        val updated = settingsDataStore.settingsFlow.first()
        assertFalse(updated.isDarkMode)
        assertEquals("en", updated.languageCode)
        assertFalse(updated.showWatermark)

        // Reset defaults
        settingsDataStore.setDarkMode(true)
        settingsDataStore.setLanguage("ar")
        settingsDataStore.setShowWatermark(true)
    }

    @Test
    fun `quote designer renders high resolution png bitmap`() = runBlocking {
        val bitmap = QuoteActions.renderQuoteBitmap(
            context = context,
            text = "الهدوء أرقى أشكال القوة.",
            background = DesignerBackground.ROYAL_PLUM,
            font = DesignerFont.AMIRI,
            textColor = InkWhite,
            fontSizeSp = 24f,
            lineHeightMultiplier = 1.5f,
            alignment = DesignerAlign.CENTER,
            showWatermark = true
        )
        assertNotNull(bitmap)
        assertEquals(1080, bitmap.width)
        assertEquals(1350, bitmap.height)
        bitmap.recycle()
    }

    @Test
    fun `daily notification settings channel and next trigger work properly`() = runBlocking {
        settingsDataStore.setDailyNotificationEnabled(true)
        settingsDataStore.setNotificationTime(20, 30)

        val saved = settingsDataStore.settingsFlow.first()
        assertTrue(saved.dailyNotificationEnabled)
        assertEquals(20, saved.notificationHour)
        assertEquals(30, saved.notificationMinute)

        // Reset defaults
        settingsDataStore.setDailyNotificationEnabled(false)
        settingsDataStore.setNotificationTime(9, 0)

        // Next trigger calculation: time earlier than now rolls to next day
        val fixedNow = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.DECEMBER)
            set(Calendar.DAY_OF_MONTH, 28)
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val nextMorning = DailyQuoteNotificationHelper.computeNextTriggerMillis(9, 0, fixedNow)
        assertTrue("Earlier hour should schedule for next day", nextMorning > fixedNow)
        val calMorning = Calendar.getInstance().apply { timeInMillis = nextMorning }
        assertEquals(29, calMorning.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, calMorning.get(Calendar.HOUR_OF_DAY))

        val laterToday = DailyQuoteNotificationHelper.computeNextTriggerMillis(15, 45, fixedNow)
        val calLater = Calendar.getInstance().apply { timeInMillis = laterToday }
        assertEquals(28, calLater.get(Calendar.DAY_OF_MONTH))
        assertEquals(15, calLater.get(Calendar.HOUR_OF_DAY))
        assertEquals(45, calLater.get(Calendar.MINUTE))

        // Notification channel creation
        DailyQuoteNotificationHelper.createNotificationChannel(context, "ar")
        val nm = context.getSystemService(NotificationManager::class.java)
        val channel = nm?.getNotificationChannel(DailyQuoteNotificationHelper.CHANNEL_ID)
        assertNotNull("Expected daily quote notification channel to be created", channel)
    }
}
