package com.example.journalx.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.journalx.JournalXApplication
import com.example.journalx.data.EntryMood
import com.example.journalx.data.JournalEntry
import com.example.journalx.domain.EntryValidator
import com.example.journalx.ui.components.PHOTO_DIR
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Editable state of the entry editor.
 *
 * @property loading `true` while an existing entry is being read from the database.
 * @property isEditing `true` when updating an existing entry, `false` when creating one.
 * @property saved Set once the entry has been persisted; the activity then closes.
 * @property fatalError Non-null when the requested entry does not exist.
 */
data class EditUiState(
    val loading: Boolean = false,
    val isEditing: Boolean = false,
    val title: String = "",
    val body: String = "",
    val mood: EntryMood = EntryMood.REFLECTIVE,
    val tagsInput: String = "",
    val photos: List<String> = emptyList(),
    val removedPhotos: List<String> = emptyList(),
    val titleError: String? = null,
    val bodyError: String? = null,
    val photoError: String? = null,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val fatalError: String? = null,
)

/**
 * View model behind [EditEntryActivity]; implements the "add entry" and "update entry"
 * flows, including validation, tag normalisation and photo import into app-private storage.
 */
class EditViewModel(
    application: Application,
    private val entryId: Long,
) : AndroidViewModel(application) {

    private val repository = (application as JournalXApplication).container.repository
    private val _uiState = MutableStateFlow(
        EditUiState(loading = entryId != 0L, isEditing = entryId != 0L),
    )
    val uiState: StateFlow<EditUiState> = _uiState.asStateFlow()

    /** The entry as currently stored, used as the base for updates. */
    private var original: JournalEntry? = null

    init {
        if (entryId != 0L) {
            viewModelScope.launch {
                val entry = repository.getEntry(entryId)
                original = entry
                _uiState.update { state ->
                    if (entry == null) {
                        state.copy(loading = false, fatalError = "This entry no longer exists.")
                    } else {
                        state.copy(
                            loading = false,
                            title = entry.title,
                            body = entry.body,
                            mood = entry.mood,
                            tagsInput = EntryValidator.formatTags(entry.tags),
                            photos = entry.photos,
                        )
                    }
                }
            }
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value, titleError = null) }

    fun onBodyChange(value: String) = _uiState.update { it.copy(body = value, bodyError = null) }

    fun onMoodSelect(mood: EntryMood) = _uiState.update { it.copy(mood = mood) }

    fun onTagsChange(value: String) = _uiState.update { it.copy(tagsInput = value) }

    /**
     * Copies a photo picked through the system photo picker into app-private storage and
     * attaches it to the entry being edited (up to [EntryValidator.MAX_PHOTOS]).
     */
    fun addPhoto(uri: Uri) {
        if (_uiState.value.photos.size >= EntryValidator.MAX_PHOTOS) {
            _uiState.update { it.copy(photoError = "You can attach up to ${EntryValidator.MAX_PHOTOS} photos") }
            return
        }
        viewModelScope.launch {
            val name = withContext(Dispatchers.IO) {
                runCatching { copyPhotoToPrivateStorage(uri) }.getOrNull()
            }
            if (name == null) {
                _uiState.update { it.copy(photoError = "Could not attach that photo") }
            } else {
                _uiState.update { it.copy(photos = it.photos + name, photoError = null) }
            }
        }
    }

    /** Detaches a photo; the file itself is deleted once the entry is saved. */
    fun removePhoto(name: String) {
        _uiState.update {
            it.copy(photos = it.photos - name, removedPhotos = it.removedPhotos + name, photoError = null)
        }
    }

    /** Validates the form and inserts or updates the entry in the database. */
    fun save() {
        val state = _uiState.value
        if (state.saving || state.loading) return

        val validation = EntryValidator.validate(state.title, state.body)
        if (!validation.isValid) {
            _uiState.update { it.copy(titleError = validation.titleError, bodyError = validation.bodyError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(saving = true) }
            val title = state.title.trim()
            val body = state.body.trim()
            val tags = EntryValidator.parseTags(state.tagsInput)
            val existing = original
            if (existing != null) {
                repository.update(
                    existing.copy(title = title, body = body, mood = state.mood, tags = tags, photos = state.photos),
                )
            } else {
                repository.add(
                    JournalEntry(title = title, body = body, mood = state.mood, tags = tags, photos = state.photos),
                )
            }
            deleteFiles(state.removedPhotos)
            _uiState.update { it.copy(saving = false, saved = true) }
        }
    }

    private fun copyPhotoToPrivateStorage(uri: Uri): String {
        val app = getApplication<Application>()
        val dir = File(app.filesDir, PHOTO_DIR).apply { mkdirs() }
        val name = "photo_${System.currentTimeMillis()}.jpg"
        val target = File(dir, name)
        val input = app.contentResolver.openInputStream(uri) ?: error("Cannot open $uri")
        input.use { source -> target.outputStream().use { sink -> source.copyTo(sink) } }
        return name
    }

    private suspend fun deleteFiles(names: List<String>) {
        if (names.isEmpty()) return
        withContext(Dispatchers.IO) {
            val dir = File(getApplication<Application>().filesDir, PHOTO_DIR)
            names.forEach { File(dir, it).delete() }
        }
    }

    companion object {
        /** Factory that injects the entry id (0 for a new entry). */
        fun factory(application: Application, entryId: Long): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { EditViewModel(application, entryId) }
            }
    }
}
