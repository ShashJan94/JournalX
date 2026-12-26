package com.example.journalx

import android.app.Application
import android.content.Context
import com.example.journalx.data.JournalDatabase
import com.example.journalx.data.JournalRepository
import com.example.journalx.data.RoomJournalRepository

/**
 * Hand-wired dependency graph. One instance lives in [JournalXApplication]
 * and is shared by every activity and view model.
 */
class AppContainer(context: Context) {
    private val database: JournalDatabase = JournalDatabase.get(context)

    /** Repository used by all screens. */
    val repository: JournalRepository = RoomJournalRepository(database.journalDao())
}

/**
 * Application entry point; owns the [AppContainer] so view models can reach the repository
 * through `(application as JournalXApplication).container.repository`.
 */
class JournalXApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
