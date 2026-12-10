package service

import ie.setu.model.Item
import ie.setu.model.Note
import ie.setu.service.NoteService
import ie.setu.service.NotesFormat
import ie.setu.service.NotesWorkspace
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import java.io.File

class NotesWorkspaceTest {
    @TempDir
    lateinit var directory: File

    @ParameterizedTest
    @EnumSource(NotesFormat::class)
    fun `a shared item survives a save and reload with both links`(format: NotesFormat) {
        val data = NotesWorkspace(directory, format)
        data.notes.addNote(Note(title = "Kotlin Assignment"))
        data.notes.addNote(Note(title = "Weekly Tasks"))
        data.items.addItem(Item(description = "Complete JUnit tests"))
        data.items.addItem(Item(description = "Write README"))
        data.items.completeItem(0)
        assertTrue(data.noteItems.addItemToNote(0, 0))
        assertTrue(data.noteItems.addItemToNote(0, 1))
        assertTrue(data.noteItems.addItemToNote(1, 0))
        assertFalse(data.noteItems.addItemToNote(1, 0))
        assertFalse(data.noteItems.addItemToNote(5, 0))
        assertFalse(data.noteItems.addItemToNote(0, 5))
        data.store()

        val restored = NotesWorkspace(directory, format).load()
        assertEquals("Kotlin Assignment", restored.notes.findNoteById(0)?.title)
        assertEquals("Weekly Tasks", restored.notes.findNoteById(1)?.title)
        assertEquals(listOf(0, 1), restored.noteItems.getItemIdsForNote(0))
        assertEquals(listOf(0), restored.noteItems.getItemIdsForNote(1))
        assertEquals(listOf("Complete JUnit tests"), restored.items.searchItemsByDescription("junit").map { it.description })
        assertEquals(2, restored.items.numberOfItems())
        assertEquals(1, restored.items.numberOfCompletedItems())
        assertEquals(1, restored.items.numberOfIncompleteItems())
        assertEquals(2, restored.items.addItem(Item(description = "New")).id)

        assertTrue(restored.deleteNote(0))
        restored.store()
        val afterDeletion = NotesWorkspace(directory, format).load()
        assertTrue(afterDeletion.noteItems.getItemIdsForNote(0).isEmpty())
        assertEquals(listOf(0), afterDeletion.noteItems.getItemIdsForNote(1))
        assertEquals("Complete JUnit tests", afterDeletion.items.findItemById(0)?.description)
    }

    @ParameterizedTest
    @EnumSource(NotesFormat::class)
    fun `notes only saves load with an empty item collection`(format: NotesFormat) {
        val notes = NoteService(format.serializer(File(directory, "notes.${format.extension}")))
        notes.addNote(Note(title = "Existing note"))
        notes.store()

        val restored = NotesWorkspace(directory, format).load()
        assertEquals("Existing note", restored.notes.findNoteById(0)?.title)
        assertTrue(restored.items.getItems().isEmpty())
        assertTrue(restored.noteItems.getItemIdsForNote(0).isEmpty())
        restored.store()
        assertTrue(
            restored
                .load()
                .items
                .getItems()
                .isEmpty(),
        )
    }

    @ParameterizedTest
    @EnumSource(NotesFormat::class)
    fun `a failed load does not replace the live collections`(format: NotesFormat) {
        val data = NotesWorkspace(directory, format)
        data.notes.addNote(Note(title = "Saved note"))
        data.store()
        data.notes.addNote(Note(title = "Unsaved note"))
        assertTrue(File(directory, "items.${format.extension}").delete())

        assertThrows(IllegalArgumentException::class.java) { data.load() }
        assertEquals("Unsaved note", data.notes.findNoteById(1)?.title)
    }
}
