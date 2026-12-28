package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.QuoteEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.UserSettings
import com.example.data.repository.QuoteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class KalimaViewModel(
    private val repository: QuoteRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    val settings: StateFlow<UserSettings> = settingsDataStore.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    val allQuotes: StateFlow<List<QuoteEntity>> = repository.allQuotes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val featuredQuotes: StateFlow<List<QuoteEntity>> = repository.featuredQuotes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favorites: StateFlow<List<QuoteEntity>> = repository.favorites
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _dailyQuoteOffset = MutableStateFlow(0)
    val dailyQuoteOffset: StateFlow<Int> = _dailyQuoteOffset.asStateFlow()

    val quoteOfTheDay: StateFlow<QuoteEntity?> = combine(
        featuredQuotes,
        allQuotes,
        _dailyQuoteOffset
    ) { featured, all, offset ->
        val pool = if (featured.isNotEmpty()) featured else all
        if (pool.isEmpty()) {
            null
        } else {
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            val index = Math.floorMod(dayOfYear + offset, pool.size)
            pool[index]
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedSearchCategory = MutableStateFlow<String?>(null)
    val selectedSearchCategory: StateFlow<String?> = _selectedSearchCategory.asStateFlow()

    val searchResults: StateFlow<List<QuoteEntity>> = combine(
        _searchQuery,
        _selectedSearchCategory
    ) { query, cat -> query to cat }
        .flatMapLatest { (query, cat) ->
            repository.searchQuotes(query, cat)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun observeCategory(categoryId: String): Flow<List<QuoteEntity>> =
        repository.quotesByCategory(categoryId)

    suspend fun getQuoteById(id: Long): QuoteEntity? =
        repository.getQuoteById(id)

    fun nextDailyQuote() {
        _dailyQuoteOffset.value += 1
    }

    fun toggleFavorite(quote: QuoteEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(quote)
        }
    }

    fun clearAllFavorites() {
        viewModelScope.launch {
            repository.clearAllFavorites()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectSearchCategory(categoryId: String?) {
        _selectedSearchCategory.value = categoryId
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setDarkMode(enabled)
        }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch {
            settingsDataStore.setLanguage(code)
        }
    }

    fun setShowWatermark(show: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setShowWatermark(show)
        }
    }

    fun setDailyNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setDailyNotificationEnabled(enabled)
        }
    }

    fun setNotificationTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsDataStore.setNotificationTime(hour, minute)
        }
    }

    class Factory(
        private val repository: QuoteRepository,
        private val settingsDataStore: SettingsDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KalimaViewModel(repository, settingsDataStore) as T
        }
    }
}
