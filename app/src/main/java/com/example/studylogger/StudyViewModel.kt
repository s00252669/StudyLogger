package com.example.studylogger

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// What the user has typed into the Add / Edit form.
data class SessionForm(
    val id: Int = 0,
    val module: String = "Mobile Apps",
    val title: String = "",
    val minutes: String = "",
    val date: Long = System.currentTimeMillis(),
    val notes: String = "",
    val photoPath: String? = null
)

class StudyViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = StudyDatabase.getDatabase(application).studySessionDao()

    val sessions: StateFlow<List<StudySession>> = dao.getAllSessions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    var form by mutableStateOf(SessionForm())
        private set

    fun startNewSession(minutes: Int = 0) {
        form = SessionForm(minutes = if (minutes > 0) minutes.toString() else "")
    }

    fun startEditing(session: StudySession) {
        form = SessionForm(
            id = session.id,
            module = session.module,
            title = session.title,
            minutes = session.minutes.toString(),
            date = session.date,
            notes = session.notes,
            photoPath = session.photoPath
        )
    }

    fun updateForm(newForm: SessionForm) {
        form = newForm
    }

    fun setPhoto(path: String) {
        form = form.copy(photoPath = path)
    }

    fun isFormValid(): Boolean {
        val minutes = form.minutes.toIntOrNull() ?: 0
        return form.title.isNotBlank() && minutes > 0
    }

    fun saveSession() {
        val session = StudySession(
            id = form.id,
            module = form.module,
            title = form.title.trim(),
            minutes = form.minutes.toIntOrNull() ?: 0,
            date = form.date,
            notes = form.notes.trim(),
            photoPath = form.photoPath
        )
        viewModelScope.launch {
            if (session.id == 0) {
                dao.insert(session)
            } else {
                dao.update(session)
            }
        }
    }

    fun deleteSession(session: StudySession) {
        viewModelScope.launch {
            dao.delete(session)
        }
    }

    fun deleteAllSessions() {
        viewModelScope.launch {
            dao.deleteAll()
        }
    }
}