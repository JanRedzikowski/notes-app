package utils

import ie.setu.model.NoteStatus
import ie.setu.utils.parseCategory
import ie.setu.utils.parsePriority
import ie.setu.utils.parseStatus
import ie.setu.utils.parseTags
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class NoteInputTest {
    @Test
    fun `priority accepts boundaries and rejects invalid input`() {
        assertEquals(1, parsePriority(" 1 "))
        assertEquals(5, parsePriority("5"))
        assertNull(parsePriority("0"))
        assertNull(parsePriority("6"))
        assertNull(parsePriority("high"))
    }

    @Test
    fun `category accepts known values regardless of case`() {
        assertEquals("College", parseCategory(" college "))
        assertNull(parseCategory("Travel"))
    }

    @Test
    fun `status accepts known values regardless of case`() {
        assertEquals(NoteStatus.DOING, parseStatus("doing"))
        assertNull(parseStatus("waiting"))
    }

    @Test
    fun `tags trim whitespace and remove blanks and duplicates`() {
        assertEquals(listOf("Kotlin", "Exam"), parseTags(" Kotlin, , Exam, kotlin"))
        assertTrue(parseTags("").isEmpty())
    }
}
