package com.example.journalx.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * The app's single Room database. A process-wide singleton instance is created
 * lazily through [get]; the exported schema lives in `app/schemas/`.
 */
@Database(entities = [JournalEntry::class], version = 1, exportSchema = true)
@TypeConverters(Converters::class)
abstract class JournalDatabase : RoomDatabase() {

    abstract fun journalDao(): JournalDao

    companion object {
        private const val DATABASE_NAME = "journalx.db"

        @Volatile
        private var instance: JournalDatabase? = null

        /** Returns the shared database, creating it on first access (thread-safe). */
        fun get(context: Context): JournalDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    JournalDatabase::class.java,
                    DATABASE_NAME,
                ).build().also { instance = it }
            }
    }
}
