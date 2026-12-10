package service

import ie.setu.model.Note
import ie.setu.service.NoteService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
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
            assertEquals(note().copy(id = 0, isArchived = false), empty.findNoteById(0))
        }

        @Test
        fun `new notes are active`() {
            empty.addNote(note())
            assertFalse(requireNotNull(empty.findNoteById(0)).isArchived)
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
    inner class Reports {
        @Test
        fun `active report excludes archived notes`() {
            populated.archiveNote(1)
            assertEquals(listOf(0, 2, 3), populated.getActiveNotes().map { it.id })
        }

        @Test
        fun `active report handles empty all active and all archived collections`() {
            assertTrue(empty.getActiveNotes().isEmpty())
            assertEquals(populated.getNotes(), populated.getActiveNotes())
            for (note in populated.getNotes()) {
                populated.archiveNote(note.id)
            }
            assertTrue(populated.getActiveNotes().isEmpty())
        }

        @Test
        fun `archived report includes only archived notes`() {
            assertTrue(empty.getArchivedNotes().isEmpty())
            assertTrue(populated.getArchivedNotes().isEmpty())
            populated.archiveNote(2)
            assertEquals(listOf(2), populated.getArchivedNotes().map { it.id })
        }

        @Test
        fun `category report ignores case and excludes other categories`() {
            assertTrue(empty.getNotesByCategory("Work").isEmpty())
            assertTrue(populated.getNotesByCategory("Missing").isEmpty())
            assertEquals(listOf(2), populated.getNotesByCategory("home").map { it.id })
            assertEquals(listOf(0, 1), populated.getNotesByCategory("WORK").map { it.id })
        }

        @Test
        fun `priority report includes all matches including archived notes`() {
            populated.archiveNote(2)
            assertEquals(listOf(0, 2), populated.getNotesByPriority(1).map { it.id })
            assertTrue(populated.getNotesByPriority(5).isEmpty())
            assertTrue(empty.getNotesByPriority(1).isEmpty())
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

    @Nested
    inner class UpdateNotes {
        @Test
        fun `updating an existing note returns true`() {
            assertTrue(populated.updateNote(1, note()))
        }

        @Test
        fun `updating an unknown note returns false`() {
            assertFalse(populated.updateNote(99, note()))
        }

        @Test
        fun `updating an empty service returns false`() {
            assertFalse(empty.updateNote(0, note()))
        }

        @Test
        fun `updating replaces the stored values`() {
            val updated = Note(1, "Updated", "New body", 5, "Social", true)
            populated.updateNote(1, updated)
            assertEquals(updated, populated.findNoteById(1))
        }

        @Test
        fun `updating keeps the size the same`() {
            populated.updateNote(1, note())
            assertEquals(4, populated.getNotes().size)
        }

        @Test
        fun `updating preserves the original ID`() {
            populated.updateNote(1, note())
            assertNotNull(populated.findNoteById(1))
            assertNull(populated.findNoteById(99))
        }
    }

    @Nested
    inner class FindNotes {
        @Test
        fun `find uses IDs after a deletion`() {
            populated.deleteNote(1)
            assertEquals("Title", populated.findNoteById(2)?.title)
        }

        @Test
        fun `a missing ID returns null`() {
            assertNull(populated.findNoteById(99))
            assertNull(empty.findNoteById(0))
        }
    }

    @Nested
    inner class CountNotes {
        @Test
        fun `a populated service starts with every note active`() {
            assertEquals(4, populated.numberOfNotes())
            assertEquals(4, populated.numberOfActiveNotes())
            assertEquals(0, populated.numberOfArchivedNotes())
        }

        @Test
        fun `archiving every note leaves zero active notes`() {
            for (note in populated.getNotes()) {
                populated.archiveNote(note.id)
            }
            assertEquals(0, populated.numberOfActiveNotes())
            assertEquals(4, populated.numberOfArchivedNotes())
        }

        @Test
        fun `category counts retain exact case matching`() {
            assertEquals(1, populated.numberOfNotesByCategory("Home"))
            assertEquals(0, populated.numberOfNotesByCategory("home"))
        }

        @Test
        fun `empty counts are zero`() {
            assertEquals(0, empty.numberOfNotes())
            assertEquals(0, empty.numberOfActiveNotes())
            assertEquals(0, empty.numberOfArchivedNotes())
            assertEquals(0, empty.numberOfNotesByCategory("Work"))
            assertEquals(0, empty.numberOfNotesByPriority(1))
        }

        @Test
        fun `archiving moves a note from active to archived`() {
            assertTrue(populated.archiveNote(1))
            assertEquals(4, populated.numberOfNotes())
            assertEquals(3, populated.numberOfActiveNotes())
            assertEquals(1, populated.numberOfArchivedNotes())
        }

        @Test
        fun `category counts include archived notes`() {
            populated.archiveNote(1)
            assertEquals(2, populated.numberOfNotesByCategory("Work"))
            assertEquals(0, populated.numberOfNotesByCategory("Missing"))
        }

        @Test
        fun `priority counts include archived notes`() {
            populated.archiveNote(0)
            assertEquals(2, populated.numberOfNotesByPriority(1))
            assertEquals(0, populated.numberOfNotesByPriority(5))
        }
    }

    @Nested
    inner class ArchiveNotes {
        @Test
        fun `archiving an active note changes its stored status`() {
            assertTrue(populated.archiveNote(1))
            assertTrue(requireNotNull(populated.findNoteById(1)).isArchived)
        }

        @Test
        fun `unknown and already archived IDs return false`() {
            assertFalse(empty.archiveNote(0))
            assertFalse(populated.archiveNote(99))
            assertTrue(populated.archiveNote(1))
            assertFalse(populated.archiveNote(1))
        }
    }

    @Nested
    inner class SearchMethods {
        @Test
        fun `search finds a case insensitive title substring`() {
            assertEquals(listOf(1), populated.searchNotesByContent("eCoN").map { it.id })
        }

        @Test
        fun `search finds a body substring in active and archived notes`() {
            populated.archiveNote(2)
            assertEquals(listOf(0, 1, 2, 3), populated.searchNotesByContent("boD").map { it.id })
        }

        @Test
        fun `search returns a note once when title and body both match`() {
            empty.addNote(Note(title = "Kotlin tips", body = "Practice Kotlin"))
            assertEquals(1, empty.searchNotesByContent("Kotlin").size)
        }

        @Test
        fun `search returns no results when missing or empty`() {
            assertTrue(populated.searchNotesByContent("missing").isEmpty())
            assertTrue(empty.searchNotesByContent("Title").isEmpty())
        }
    }
}
