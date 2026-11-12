package service

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import  ie.setu.model.Note
import ie.setu.listNotes
import  ie.setu.service.NoteService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
class NoteServiceTest {

    private lateinit var emptyNoteService: NoteService
    private lateinit var populatedNoteService: NoteService
    private lateinit var note1: Note
    private lateinit var note2: Note
    private lateinit var note3: Note
    private lateinit var note4: Note

    @BeforeEach
    fun setUp() {
        emptyNoteService = NoteService()
        populatedNoteService = NoteService()

        note1 = Note(0, "Test1", "Body1", 1, "Work", false)
        note2 = Note(0, "Test2", "Body2", 2, "Work", true)
        note3 = Note(0, "Test3", "Body3", 3, "Work", false)
        note4 = Note(0, "Test4", "Body4", 4, "Work", true)

        populatedNoteService.addNote(note1)
        populatedNoteService.addNote(note2)
        populatedNoteService.addNote(note3)
        populatedNoteService.addNote(note4)

    }


    @Test
    fun `add note to an empty service increases size correctly`() {
        val emptyNoteService = NoteService()
        val note1 = Note(0, "Test1", "Body1", 1, "Work", false)
        assertEquals(0, emptyNoteService.getNotes().size)
        emptyNoteService.addNote(note1)
        assertEquals(1, emptyNoteService.getNotes().size)
    }

    @Test
    fun `add note to an populated service increases size correctly`() {
        val populatedNoteService = NoteService()
        val note1 = Note(0, "Test1", "Body1", 1, "Work", false)
        val note2 = Note(0, "Test2", "Body2", 2, "Work", false)
        val note3 = Note(0, "Test3", "Body3", 3, "Work", false)
        val note4 = Note(0, "Test4", "Body4", 4, "Work", false)

        populatedNoteService.addNote(note1)
        populatedNoteService.addNote(note2)
        populatedNoteService.addNote(note3)

        assertEquals(3, populatedNoteService.getNotes().size)
        populatedNoteService.addNote(note4)
        assertEquals(4, populatedNoteService.getNotes().size)
    }

    @Test
    fun `add note stores correct values`() {
        val emptyNoteService = NoteService()
        val note1 = Note(0, "Test1", "Body1", 1, "Work", false)
        emptyNoteService.addNote(note1)

        val retrievedNote = emptyNoteService.getNotes().first()

        assertEquals(note1.title, retrievedNote.title)
        assertEquals(note1.body, retrievedNote.body)
        assertEquals(note1.priority, retrievedNote.priority)
        assertEquals(note1.category, retrievedNote.category)
        // Added tests for isArchived and id
        assertEquals(note1.isArchived, retrievedNote.isArchived)
        assertEquals(note1.id, retrievedNote.id)
    }

    @Test
    fun `add note sets isArchived to false`() {
        val emptyNoteService = NoteService()
        val note1 = Note(0, "Test1", "Body1", 1, "Work", false)
        val note2 = Note(0, "Test2", "Body2", 2, "Work", false)
        emptyNoteService.addNote(note1)
        emptyNoteService.addNote(note2)

        val retrievedNote1 = emptyNoteService.getNotes()[0]
        val retrievedNote2 = emptyNoteService.getNotes()[1]

        assertEquals(false, retrievedNote1.isArchived)
        assertEquals(false, retrievedNote2.isArchived)
    }

    @Test
    fun `ensure ids remain unique after multiple inserts`() {
        assertEquals(0, populatedNoteService.getNotes()[0].id)
        assertEquals(1, populatedNoteService.getNotes()[1].id)
        assertEquals(2, populatedNoteService.getNotes()[2].id)
        assertEquals(3, populatedNoteService.getNotes()[3].id)
    }


    @Nested
    inner class GetNotes {


        @Test
        fun `getNotes returns an empty list when service is empty`() {
            assertTrue(emptyNoteService.getNotes().isEmpty())
        }

        @Test
        fun `getNotes returns all notes when service is populated`() {
            val notes = populatedNoteService.getNotes()
            assertEquals(4, notes.size)

        }


        @Test
        fun `getActiveNotes returns only non archived notes`() {
            populatedNoteService.archiveNote(note1.id)
            populatedNoteService.archiveNote(note3.id)

            val activeList = populatedNoteService.getActiveNotes()

            assertEquals(2, activeList.size)
            assertTrue(activeList.all { !it.isArchived })
        }

        @Test
        fun `getActiveNotes returns empty list when no notes are stored`() {
            val activeList = emptyNoteService.getActiveNotes()
            assertTrue(activeList.isEmpty())
        }

        @Test
        fun `getActiveNotes returns empty list when all notes are archived`() {
            populatedNoteService.archiveNote(note1.id)
            populatedNoteService.archiveNote(note2.id)
            populatedNoteService.archiveNote(note3.id)
            populatedNoteService.archiveNote(note4.id)

            val activeList = populatedNoteService.getActiveNotes()

            assertTrue(activeList.isEmpty())
        }

        @Test
        fun `getActiveNotes returns all notes when none are archived`() {
            val activeList = populatedNoteService.getActiveNotes()

            assertEquals(4, activeList.size)
            assertTrue(activeList.none { it.isArchived })
        }

        @Test
        fun `getActiveNotes preserves correct count and content`() {
            populatedNoteService.archiveNote(note2.id)

            val activeList = populatedNoteService.getActiveNotes()

            assertEquals(3, activeList.size)
            assertTrue(activeList.all { !it.isArchived })

            // Assert: correct notes are present
            assertTrue(activeList.contains(note1))
            assertTrue(activeList.contains(note3))
            assertTrue(activeList.contains(note4))

        }

        @Test
        fun `getNotesByCategory handles empty list`(){
            val result = emptyNoteService.getNotesByCategory("Work")
            assertTrue(result.isEmpty())
        }

        @Test
        fun `getNotesByCategory returns all matching notes when all match`() {
            emptyNoteService.addNote(Note(0, "A", "Body A", 1, "Work", false))
            emptyNoteService.addNote(Note(0, "B", "Body B", 2, "Work", false))
            emptyNoteService.addNote(Note(0, "C", "Body C", 3, "Work", false))

            assertEquals(3, emptyNoteService.numberOfNotes())
            val result = emptyNoteService.getNotesByCategory("Work")

            assertEquals(3, result.size)
            assertTrue(result.all { it.category == "Work" })
        }

        @Test
        fun `getNotesByCategory returns no notes when the category is not in the list` () {
            val result = populatedNoteService.getNotesByCategory("Invalid Category")
            assertTrue(result.isEmpty())
        }

        @Test
        fun `getNotesByCategory returns matching categories regardless of case` () {
            val result = populatedNoteService.getNotesByCategory("home")
            assertEquals(0, result.size)
            assertTrue(result.all { it.category == "Home" })
        }

        @Test
        fun `getNotesByCategory excludes notes whose categories do not match` () {
            assertEquals(4, populatedNoteService.numberOfNotes())
            val note1 = Note(0, "Test1", "Body1", 1, "Work", false)
            val note2 = Note(0, "Test2", "Body2", 2, "Work", false)
            val note3 = Note(0, "Test3", "Body3", 3, "Work", false)
            val note4 = Note(0, "Test4", "Body4", 4, "Work", false)
            val result = populatedNoteService.getNotesByCategory("Work")
            assertEquals(4, result.size)

            assertTrue(result.contains(note1))
            assertFalse(result.contains(note2))
            assertFalse(result.contains(note3))
            assertFalse(result.contains(note4))
        }


        @Nested
        inner class DeleteNotes {

            @Test
            fun `deleting an existing note returns true`() {
                assertTrue(populatedNoteService.deleteNote(1))
            }

            @Test
            fun `deleting a non-existent note returns false`() {
                assertFalse(populatedNoteService.deleteNote(5))
            }

            @Test
            fun `deleting from an empty service returns false`() {
                assertFalse(emptyNoteService.deleteNote(1))
            }

            @Test
            fun `deleting an existing note reduces the number of notes by one`() {
                val sizeBefore = populatedNoteService.getNotes().size
                populatedNoteService.deleteNote(3)
                assertEquals(sizeBefore - 1, populatedNoteService.getNotes().size)
            }

            @Test
            fun `deleting a note removes the correct note`() {
                populatedNoteService.deleteNote(1)
                assertFalse(populatedNoteService.getNotes().any { it.id == 1 })
            }

            @Test
            fun `deleting one note does not remove other notes`() {
                populatedNoteService.deleteNote(1)
                assertTrue(populatedNoteService.getNotes().any { it.id == 0 })
                assertTrue(populatedNoteService.getNotes().any { it.id == 2 })
                assertTrue(populatedNoteService.getNotes().any { it.id == 3 })
            }


            @Nested
            inner class UpdateNotes {

                @Test
                fun `updating an existing note returns true`() {
                    val updated = Note(1, "Updated Title", "Updated Body", 5, "Work", true)
                    assertTrue(populatedNoteService.updateNote(1, updated))
                }

                @Test
                fun `updating a non existing note returns false`() {
                    val updated = Note(999, "Updated Title", "Updated Body", 5, "Work", false)
                    assertFalse(populatedNoteService.updateNote(999, updated))
                }

                @Test
                fun `updating in an empty service returns false`() {
                    val updated = Note(1, "Updated Title", "Updated Body", 5, "Work", false)
                    assertFalse(emptyNoteService.updateNote(1, updated))
                }

                @Test
                fun `updating a note changes its stored values`() {
                    val updated = Note(1, "Updated Title", "Updated Body", 5, "Personal", true)

                    populatedNoteService.updateNote(1, updated)

                    val retrieved = populatedNoteService.getNotes()[1]

                    assertEquals("Updated Title", retrieved.title)
                    assertEquals("Updated Body", retrieved.body)
                    assertEquals(5, retrieved.priority)
                    assertEquals("Personal", retrieved.category)
                    assertTrue(retrieved.isArchived)
                }

                @Test
                fun `updating a note does not change the number of notes`() {
                    val sizeBefore = populatedNoteService.getNotes().size

                    val updated = Note(1, "Updated Title", "Updated Body", 5, "Personal", true)
                    populatedNoteService.updateNote(1, updated)

                    assertEquals(sizeBefore, populatedNoteService.getNotes().size)
                }

                @Test
                fun `updating an existing note preserves its id`() {
                    val updated = Note(99, "Updated Title", "Updated Body", 5, "Work", false)

                    populatedNoteService.updateNote(1, updated)

                    assertEquals(1, populatedNoteService.getNotes()[1].id)
                }

            }
        }
    }
}