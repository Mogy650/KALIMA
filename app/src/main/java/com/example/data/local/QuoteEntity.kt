package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey val id: Long,
    val text: String,
    val categoryId: String,
    val isFavorite: Boolean = false,
    val isFeatured: Boolean = false
)
