package ie.setu.service

import ie.setu.model.Note

class NoteService {

    private val notes = ArrayList<Note>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    fun addNote(note: Note) {
        note.id = getId()
        note.isArchived = false
        notes.add(note)
    }

    fun getNotes(): List<Note> {
        return notes
    }

    fun deleteNote(id: Int): Boolean {
        return notes.removeIf { it.id == id }
    }

    fun updateNote(id: Int, updated: Note): Boolean {
        val index = notes.indexOfFirst { it.id == id }
        if (index != -1) {
            notes[index] = updated.copy(id = id)
            return true
        }
        return false
    }
    fun findNoteById(id: Int): Note? {
        return notes.find { it.id == id }
    }

    fun numberOfNotes(): Int = notes.size

    fun archiveNote(id: Int): Boolean {
        for (note in notes) {
            if (note.id == id && !note.isArchived) {
                note.isArchived = true
                return true
            }
        }
        return false
    }

    fun numberOfActiveNotes(): Int {
        var count = 0
        for (note in notes) {
            if (!note.isArchived) {
                count++
            }
        }
        return count
    }

    fun numberOfArchivedNotes(): Int {
        var count = 0
        for (note in notes) {
            if (note.isArchived) {
                count++
            }
        }
        return count
    }

    fun numberOfNotesByCategory(category: String): Int {
        var count = 0
        for (note in notes) {
            if (note.category == category) {
                count++
            }
        }
        return count
    }

    fun numberOfNotesByPriority(priority: Int): Int {
        var count = 0
        for (note in notes) {
            if (note.priority == priority) {
                count++
            }
        }
        return count
    }
}
