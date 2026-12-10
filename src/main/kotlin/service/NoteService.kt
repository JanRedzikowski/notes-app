package ie.setu.service

import ie.setu.model.Note

import ie.setu.persistence.Serializer

class NoteService(private val serializer: Serializer? = null) {

    private var notes = ArrayList<Note>()
    private var nextId = 0L

    private fun getId(): Int {
        check(nextId <= Int.MAX_VALUE) { "No note IDs are available" }
        return nextId++.toInt()
    }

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

    fun getActiveNotes(): List<Note> {
        val result = ArrayList<Note>()
        for (note in notes) {
            if (!note.isArchived) {
                result.add(note)
            }
        }
        return result
    }

    fun getNotesByCategory(category: String): List<Note> {
        val result = ArrayList<Note>()
        for (note in notes) {
            if (note.category.equals(category, ignoreCase = true)) {
                result.add(note)
            }
        }
        return result
    }

    fun getArchivedNotes(): List<Note> {
        val result = ArrayList<Note>()
        for (note in notes) {
            if (note.isArchived) {
                result.add(note)
            }
        }
        return result
    }

    fun getNotesByPriority(priority: Int): List<Note> {
        val result = ArrayList<Note>()
        for (note in notes) {
            if (note.priority == priority) {
                result.add(note)
            }
        }
        return result
    }

    fun store() {
        checkNotNull(serializer) { "No serializer configured" }.write(notes.toTypedArray())
    }

    fun load() {
        val loaded = checkNotNull(serializer) { "No serializer configured" }
            .read(Array<Note>::class.java)
        val ids = HashSet<Int>()
        for (note in loaded) {
            require(note.id >= 0 && ids.add(note.id)) { "Invalid or duplicate note ID: ${note.id}" }
        }
        nextId = maxOf(nextId, (ids.maxOrNull() ?: -1).toLong() + 1)
        notes = loaded.toCollection(ArrayList())
    }
}
