package service

import ie.setu.model.Note
import ie.setu.service.NoteService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class NoteServiceTest {
    private lateinit var empty: NoteService
    private lateinit var populated: NoteService

    private fun note() = Note(99, "Title", "Body", 1, "Work", true)

    @BeforeEach
    fun setUp() {
        empty = NoteService()
        populated = NoteService()
        populated.addNote(note())
        populated.addNote(note().copy(title = "Second", priority = 2))
        populated.addNote(note().copy(category = "Home"))
        populated.addNote(note().copy(category = "College", priority = 3))
    }

    @Nested
    inner class AddNotes {
        @Test
        fun `adding to an empty service increases the size`() {
            assertEquals(0, empty.getNotes().size)
            empty.addNote(note())
            assertEquals(1, empty.getNotes().size)
        }

        @Test
        fun `adding to a populated service increases the size`() {
            populated.addNote(note())
            assertEquals(5, populated.getNotes().size)
        }

        @Test
        fun `adding a note stores its fields`() {
            empty.addNote(note())
            assertEquals(note().copy(id = 0, isArchived = false), empty.getNotes()[0])
        }

        @Test
        fun `new notes are active`() {
            empty.addNote(note())
            assertFalse(empty.getNotes()[0].isArchived)
        }

        @Test
        fun `inserted notes are assigned unique IDs`() {
            assertEquals(listOf(0, 1, 2, 3), populated.getNotes().map { it.id })
        }
    }

    @Nested
    inner class GetNotes {
        @Test
        fun `an empty service returns an empty list`() {
            assertTrue(empty.getNotes().isEmpty())
        }

        @Test
        fun `a populated service returns all notes`() {
            assertEquals(listOf(0, 1, 2, 3), populated.getNotes().map { it.id })
        }
    }

    @Nested
    inner class DeleteNotes {
        @Test
        fun `deleting an existing note returns true`() {
            assertTrue(populated.deleteNote(1))
        }

        @Test
        fun `deleting an unknown note returns false`() {
            assertFalse(populated.deleteNote(99))
        }

        @Test
        fun `deleting from an empty service returns false`() {
            assertFalse(empty.deleteNote(0))
        }

        @Test
        fun `deleting a note reduces the size`() {
            populated.deleteNote(1)
            assertEquals(3, populated.getNotes().size)
        }

        @Test
        fun `deleting removes the requested note`() {
            populated.deleteNote(1)
            assertFalse(populated.getNotes().any { it.id == 1 })
        }

        @Test
        fun `deleting leaves the other notes in place`() {
            populated.deleteNote(1)
            assertEquals(listOf(0, 2, 3), populated.getNotes().map { it.id })
        }
    }
}
