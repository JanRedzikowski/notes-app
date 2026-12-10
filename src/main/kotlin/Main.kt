package ie.setu

import ie.setu.model.Note
import ie.setu.service.NoteService
import ie.setu.utils.readNextInt
import io.github.oshai.kotlinlogging.KotlinLogging


val noteService = NoteService()

private val logger = KotlinLogging.logger {}


fun main(){
    logger.info {"Notes App Started"}
    runMenu()
    logger.info {"Notes App Stopped"}
}

fun mainMenu(): Int{
    print("""
        > ----------------------------------
         > |        NOTE KEEPER APP         |
         > ----------------------------------
         > | NOTE MENU                      |
         > |   1) Add a note                |
         > |   2) List all notes            |
         > |   3) Update a note             |
         > |   4) Delete a note             |
         > |   5) Archive a note            |
         > |   6) Show note counts          |
         > ----------------------------------
         > |   0) Exit                      |
         > ----------------------------------
         
    """.trimIndent())
    return readNextInt("==>>") ?: -1
}

fun runMenu(){
    var input : Int
    do {
        input = mainMenu()
        when(input) {
            1 -> addNote()
            2 -> listNotes()
            3 -> updateNote()
            4 -> deleteNote()
            5 -> archiveNote()
            6 -> showNoteCounts()
            0 -> println("Exiting App")
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun addNote(){
    print("Title: ")
    val title = readlnOrNull() ?: ""

    print("Body: ")
    val body = readlnOrNull() ?: ""

    val priority = readNextInt("Priority (1-5): ")

    print("Category: ")
    val category = readlnOrNull() ?: ""

    noteService.addNote(
        Note(0, title, body, priority, category, false)
    )
}

fun listNotes(){
    for (note in noteService.getNotes()) {
        println("ID: ${note.id}\n$note")
    }
}

fun deleteNote() {
    print("Enter ID to delete: ")
    val id = readln().toInt()

    if (noteService.deleteNote(id)) {
        println("Deleted")
    } else {
        println("Not found")
    }
}

fun updateNote() {
    print("Enter ID to update: ")
    val id = readln().toInt()

    print("Title: ")
    val title = readlnOrNull() ?: ""

    print("Body: ")
    val body = readlnOrNull() ?: ""

    val priority = readNextInt("Priority (1-5): ")

    print("Category: ")
    val category = readlnOrNull() ?: ""

    print("Is archived (y/n): ")
    val archived = readlnOrNull()?.trim()?.lowercase() in listOf("y", "yes", "true")
    val updated = Note(id, title, body, priority, category, archived)
    println(if (noteService.updateNote(id, updated)) "Updated" else "Not found")
}

fun archiveNote() {
    val id = readNextInt("Enter ID to archive: ")
    println(if (noteService.archiveNote(id)) "Archived" else "Note missing or already archived")
}

fun showNoteCounts() {
    println("Total: ${noteService.numberOfNotes()}")
    println("Active: ${noteService.numberOfActiveNotes()}")
    println("Archived: ${noteService.numberOfArchivedNotes()}")
}
