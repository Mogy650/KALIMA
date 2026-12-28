package com.example.data.repository

import com.example.data.local.QuoteDao
import com.example.data.local.QuoteEntity
import com.example.data.local.SeedQuotes
import com.example.util.ArabicTextNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class QuoteRepository(private val quoteDao: QuoteDao) {

    val allQuotes: Flow<List<QuoteEntity>> = quoteDao.observeAllQuotes()
    val favorites: Flow<List<QuoteEntity>> = quoteDao.observeFavorites()
    val featuredQuotes: Flow<List<QuoteEntity>> = quoteDao.observeFeaturedQuotes()

    fun quotesByCategory(categoryId: String): Flow<List<QuoteEntity>> =
        quoteDao.observeQuotesByCategory(categoryId)

    fun searchQuotes(query: String, categoryId: String?): Flow<List<QuoteEntity>> {
        val trimmed = query.trim()
        val source = if (categoryId != null) {
            quoteDao.observeQuotesByCategory(categoryId)
        } else {
            quoteDao.observeAllQuotes()
        }
        return if (trimmed.isEmpty()) {
            source
        } else {
            source.map { list ->
                list.filter { ArabicTextNormalizer.matches(it.text, trimmed) }
                    .sortedByDescending { it.isFeatured }
            }
        }
    }

    suspend fun getQuoteById(id: Long): QuoteEntity? = quoteDao.getQuoteById(id)

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            if (quoteDao.countQuotes() == 0) {
                quoteDao.insertAll(SeedQuotes.allQuotes)
            }
        }
    }

    suspend fun toggleFavorite(quote: QuoteEntity) {
        quoteDao.setFavorite(quote.id, !quote.isFavorite)
    }

    suspend fun clearAllFavorites() {
        quoteDao.clearAllFavorites()
    }
}
