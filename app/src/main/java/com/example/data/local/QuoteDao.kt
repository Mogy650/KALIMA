package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuoteDao {
    @Query("SELECT * FROM quotes ORDER BY id ASC")
    fun observeAllQuotes(): Flow<List<QuoteEntity>>

    @Query("SELECT * FROM quotes WHERE categoryId = :categoryId ORDER BY id ASC")
    fun observeQuotesByCategory(categoryId: String): Flow<List<QuoteEntity>>

    @Query("SELECT * FROM quotes WHERE isFavorite = 1 ORDER BY id DESC")
    fun observeFavorites(): Flow<List<QuoteEntity>>

    @Query("SELECT * FROM quotes WHERE isFeatured = 1 ORDER BY id ASC")
    fun observeFeaturedQuotes(): Flow<List<QuoteEntity>>

    @Query("SELECT * FROM quotes WHERE id = :id LIMIT 1")
    suspend fun getQuoteById(id: Long): QuoteEntity?

    @Query(
        """
        SELECT * FROM quotes
        WHERE (:categoryId IS NULL OR categoryId = :categoryId)
        AND (:query = '' OR text LIKE '%' || :query || '%')
        ORDER BY isFeatured DESC, id ASC
        """
    )
    fun searchQuotes(query: String, categoryId: String?): Flow<List<QuoteEntity>>

    @Query("SELECT COUNT(*) FROM quotes")
    suspend fun countQuotes(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(quotes: List<QuoteEntity>)

    @Query("UPDATE quotes SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE quotes SET isFavorite = 0")
    suspend fun clearAllFavorites()
}
