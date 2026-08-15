package com.visionboard.app.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.visionboard.app.domain.repository.StickyNoteRepository
import com.visionboard.app.models.StickyNote
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val stickyNoteRepository: StickyNoteRepository
) : ViewModel() {
    
    val allNotes: LiveData<List<StickyNote>> = stickyNoteRepository.getAllStickyNotes()
    
    fun addNote(content: String, color: String) {
        viewModelScope.launch {
            val note = StickyNote(content, color)
            stickyNoteRepository.insertStickyNote(note)
        }
    }
    
    fun updateNote(stickyNote: StickyNote) {
        viewModelScope.launch {
            stickyNoteRepository.updateStickyNote(stickyNote)
        }
    }
    
    fun deleteNote(stickyNote: StickyNote) {
        viewModelScope.launch {
            stickyNoteRepository.deleteStickyNote(stickyNote)
        }
    }
    
    fun deleteNoteById(id: Int) {
        viewModelScope.launch {
            stickyNoteRepository.deleteStickyNoteById(id)
        }
    }
}
