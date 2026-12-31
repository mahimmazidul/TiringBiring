package com.mahimmazidul.tiringbiring.feature.notes.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.model.Note
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.usecase.ClearNotesUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ClearScope
import com.mahimmazidul.tiringbiring.core.domain.usecase.DeleteNoteUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.ObserveNotesUseCase
import com.mahimmazidul.tiringbiring.core.domain.usecase.SaveNoteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.launch

@HiltViewModel
class NotesViewModel @Inject constructor(
    observeNotes: ObserveNotesUseCase,
    private val saveNote: SaveNoteUseCase,
    private val deleteNote: DeleteNoteUseCase,
    private val clearNotes: ClearNotesUseCase,
    private val clockProvider: ClockProvider,
) : ViewModel() {

    private val zone = clockProvider.zone()
    private val _uiState = MutableStateFlow(NotesUiState(today = clockProvider.today()))
    val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeNotes().collect { notes ->
                _uiState.update { state ->
                    state.copy(isLoading = false, days = notes.groupedByDay(state.today, zone))
                }
            }
        }
    }

    fun onDraftChange(text: String) = _uiState.update { it.copy(draft = text, message = null) }

    fun onAdd() {
        val draft = _uiState.value.draft
        if (draft.isBlank()) return
        viewModelScope.launch {
            saveNote(draft)
            // The field clears only once the line is safely written.
            _uiState.update { it.copy(draft = "") }
        }
    }

    fun onStartEditing(id: String, text: String) =
        _uiState.update { it.copy(editing = EditingNote(id = id, text = text)) }

    fun onEditingChange(text: String) =
        _uiState.update { state -> state.copy(editing = state.editing?.copy(text = text)) }

    fun onCancelEditing() = _uiState.update { it.copy(editing = null) }

    fun onSaveEditing() {
        val editing = _uiState.value.editing ?: return
        if (editing.text.isBlank()) return
        viewModelScope.launch {
            saveNote(editing.text, editing.id)
            _uiState.update { it.copy(editing = null) }
        }
    }

    fun onDelete(id: String) {
        viewModelScope.launch {
            deleteNote(id)
            _uiState.update { state ->
                state.copy(
                    editing = state.editing?.takeUnless { it.id == id },
                    message = "One note deleted.",
                )
            }
        }
    }

    /** Asking is separate from clearing: the dialog says how many rows would go before it does. */
    fun onAskClear(scope: ClearScope) {
        viewModelScope.launch {
            val count = clearNotes.pending(scope)
            _uiState.update { state ->
                state.copy(
                    confirmClear = if (count == 0) null else PendingClear(scope = scope, count = count),
                    message = if (count == 0) emptyMessage(scope) else state.message,
                )
            }
        }
    }

    fun onCancelClear() = _uiState.update { it.copy(confirmClear = null) }

    fun onConfirmClear() {
        val pending = _uiState.value.confirmClear ?: return
        viewModelScope.launch {
            val removed = clearNotes(pending.scope)
            _uiState.update { state ->
                state.copy(
                    confirmClear = null,
                    editing = null,
                    message = if (removed == 1) "One note cleared." else "$removed notes cleared.",
                )
            }
        }
    }

    fun onDismissMessage() = _uiState.update { it.copy(message = null) }

    private fun emptyMessage(scope: ClearScope): String = when (scope) {
        ClearScope.BEFORE_TODAY -> "Nothing older than today to clear."
        ClearScope.ALL -> "There is nothing written yet."
    }
}

/**
 * Groups by the day the note belongs to, newest day first, and marks today.
 *
 * The screen does not re-sort anything: one function decides the order of both levels, so a day can
 * never appear twice — which is what a `groupBy` over an unordered list produces.
 */
internal fun List<Note>.groupedByDay(today: LocalDate, zone: ZoneId): List<NoteDay> =
    groupBy { it.day }
        .toSortedMap(compareByDescending { it })
        .map { (day, notes) ->
            NoteDay(
                day = day,
                notes = notes.sortedByDescending { it.createdAt }.map { note ->
                    NoteLine(
                        id = note.id,
                        text = note.text,
                        time = note.createdAt.atZone(zone).toLocalTime(),
                    )
                },
                isToday = day == today,
            )
        }
