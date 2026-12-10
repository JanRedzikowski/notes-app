package service

import ie.setu.model.Note
import ie.setu.model.NoteStatus
import ie.setu.persistence.JSONSerializer
import ie.setu.persistence.Serializer
import ie.setu.persistence.XMLSerializer
import ie.setu.service.NoteService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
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
        source.addNote(note("Second").copy(status = NoteStatus.DOING, tags = listOf("exam", "Kotlin")))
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

    @ParameterizedTest
    @ValueSource(strings = ["xml", "json"])
    fun `v3 notes load with default status and tags`(format: String) {
        val file = directory.resolve("notes.$format").toFile()
        file.writeText(
            if (format == "json") {
                """[{"id":7,"title":"Old note","body":"Body","priority":1,"category":"Home","archived":false}]"""
            } else {
                """<Notes><item><id>7</id><title>Old note</title><body>Body</body><priority>1</priority><category>Home</category><archived>false</archived></item></Notes>"""
            },
        )
        val loaded = NoteService(serializer(format))
        loaded.load()
        val note = requireNotNull(loaded.findNoteById(7))
        assertEquals("Old note", note.title)
        assertEquals(NoteStatus.TODO, note.status)
        assertTrue(note.tags.isEmpty())
    }
}
