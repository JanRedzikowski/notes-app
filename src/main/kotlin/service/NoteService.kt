package ie.setu.service

import ie.setu.model.Note

import ie.setu.persistence.Serializer

/**
 * Manages notes, reports, and ID-based lookup for a single collection.
 *
 * @constructor Creates an empty note collection.
 * @property serializer Reads and writes saved notes when persistence is needed.
 */
class NoteService(private val serializer: Serializer? = null) {

    private var notes = ArrayList<Note>()
    private var nextId = 0L

    private fun getId(): Int {
        check(nextId <= Int.MAX_VALUE) { "No note IDs are available" }
        return nextId++.toInt()
    }

    /**
     * Adds [note] as active and assigns the next available ID.
     *
     * @param note The note to add. Its ID and archive flag are set by the service.
     */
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
    /**
     * Looks up a note using its stored [id].
     *
     * @return The matching note, or `null` when the ID is unknown.
     */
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

    fun numberOfActiveNotes(): Int =
        notes.count { !it.isArchived }

    fun numberOfArchivedNotes(): Int =
        notes.count { it.isArchived }

    fun numberOfNotesByCategory(category: String): Int =
        notes.count { it.category == category }

    fun numberOfNotesByPriority(priority: Int): Int =
        notes.count { it.priority == priority }

    fun getActiveNotes(): List<Note> =
        notes.filter { !it.isArchived }

    fun getNotesByCategory(category: String): List<Note> =
        notes.filter { it.category.equals(category, ignoreCase = true) }

    fun getArchivedNotes(): List<Note> =
        notes.filter { it.isArchived }

    fun getNotesByPriority(priority: Int): List<Note> =
        notes.filter { it.priority == priority }

    fun searchNotesByContent(content: String): List<Note> =
        notes.filter { note ->
            note.title.contains(content, ignoreCase = true) ||
                note.body.contains(content, ignoreCase = true)
        }

    fun store() {
        checkNotNull(serializer) { "No serializer configured" }.write(notes.toTypedArray())
    }

    /**
     * Replaces the current notes with valid saved notes and advances the next ID.
     *
     * @throws IllegalArgumentException If a saved ID is negative or duplicated.
     */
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
