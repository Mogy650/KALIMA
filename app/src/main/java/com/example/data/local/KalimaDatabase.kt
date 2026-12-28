package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(entities = [QuoteEntity::class], version = 1, exportSchema = false)
abstract class KalimaDatabase : RoomDatabase() {
    abstract fun quoteDao(): QuoteDao

    companion object {
        @Volatile
        private var instance: KalimaDatabase? = null

        fun getInstance(context: Context): KalimaDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }
        }

        private fun buildDatabase(context: Context): KalimaDatabase {
            lateinit var db: KalimaDatabase
            db = Room.databaseBuilder(
                context,
                KalimaDatabase::class.java,
                "kalima_quotes.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(sqliteDb: SupportSQLiteDatabase) {
                        super.onCreate(sqliteDb)
                        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                            db.quoteDao().insertAll(SeedQuotes.allQuotes)
                        }
                    }
                })
                .build()
            return db
        }
    }
}
