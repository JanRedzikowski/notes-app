package service

import ie.setu.model.Note
import ie.setu.persistence.JSONSerializer
import ie.setu.persistence.Serializer
import ie.setu.persistence.XMLSerializer
import ie.setu.service.NoteService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.nio.file.Path

class NotePersistenceTest {
    @TempDir
    lateinit var directory: Path

    private fun serializer(format: String): Serializer {
        val file = directory.resolve("notes.$format").toFile()
        return if (format == "xml") XMLSerializer(file) else JSONSerializer(file)
    }

    private fun note(title: String) = Note(0, title, "Body <&>", 3, "College", false)

    @ParameterizedTest
    @ValueSource(strings = ["xml", "json"])
    fun `empty collections round trip`(format: String) {
        NoteService(serializer(format)).store()
        val loaded = NoteService(serializer(format))
        loaded.load()
        assertTrue(loaded.getNotes().isEmpty())
    }

    @ParameterizedTest
    @ValueSource(strings = ["xml", "json"])
    fun `load preserves all fields and replaces in memory notes`(format: String) {
        val source = NoteService(serializer(format))
        source.addNote(note("First"))
        source.addNote(note("Second"))
        source.archiveNote(1)
        source.store()

        val loaded = NoteService(serializer(format))
        loaded.addNote(note("Temporary"))
        loaded.load()
        assertEquals(source.getNotes(), loaded.getNotes())
    }

    @ParameterizedTest
    @ValueSource(strings = ["xml", "json"])
    fun `adding after load gives the note a unique ID`(format: String) {
        val storage = serializer(format)
        storage.write(arrayOf(note("Saved").copy(id = 9)))
        val loaded = NoteService(storage)
        loaded.load()
        loaded.addNote(note("New"))
        assertEquals(listOf(9, 10), loaded.getNotes().map { it.id })
    }

    @ParameterizedTest
    @ValueSource(strings = ["xml", "json"])
    fun `duplicate IDs are rejected without replacing the current notes`(format: String) {
        val storage = serializer(format)
        storage.write(arrayOf(note("One"), note("Two")))
        val loaded = NoteService(storage)
        loaded.addNote(note("Keep"))
        assertThrows(IllegalArgumentException::class.java) { loaded.load() }
        assertEquals(listOf("Keep"), loaded.getNotes().map { it.title })
    }
}
