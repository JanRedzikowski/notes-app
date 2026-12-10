package ie.setu

import ie.setu.model.Note
import ie.setu.persistence.JSONSerializer
import ie.setu.persistence.XMLSerializer
import java.io.File
import ie.setu.service.NoteService
import ie.setu.utils.noteCategories
import ie.setu.utils.parseCategory
import ie.setu.utils.parsePriority
import ie.setu.utils.parseStatus
import ie.setu.utils.parseTags
import ie.setu.utils.readNextInt
import io.github.oshai.kotlinlogging.KotlinLogging


val noteService = NoteService(JSONSerializer(File("notes.json")))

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
         > |   2) List notes                |
         > |   3) Update a note             |
         > |   4) Delete a note             |
         > |   5) Archive a note            |
         > |   6) Save notes                |
         > |   7) Load notes                |
         > |   8) Search note contents      |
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
            2 -> listMenu()
            3 -> updateNote()
            4 -> deleteNote()
            5 -> archiveNote()
            6 -> save()
            7 -> load()
            8 -> searchNotes()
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

    val priority = readValidated("Priority (1-5): ", ::parsePriority) ?: return
    val category = readValidated("Category (${noteCategories.joinToString()}): ") {
        parseCategory(it)
    } ?: return
    val status = readValidated("Status (TODO, DOING, DONE): ", ::parseStatus) ?: return
    print("Tags (comma-separated, optional): ")
    val tags = parseTags(readlnOrNull() ?: return)

    noteService.addNote(
        Note(0, title, body, priority, category, false, status, tags)
    )
}

fun listMenu() {
    println("""
        1) List all notes
        2) List active notes
        3) List archived notes
        4) List notes by category
        5) List notes by priority
        0) Back
    """.trimIndent())
    when (readNextInt("Report: ")) {
        1 -> printNotes(noteService.getNotes())
        2 -> printNotes(noteService.getActiveNotes())
        3 -> printNotes(noteService.getArchivedNotes())
        4 -> {
            print("Category: ")
            printNotes(noteService.getNotesByCategory(readln().trim()))
        }
        5 -> printNotes(noteService.getNotesByPriority(readNextInt("Priority: ")))
        0 -> return
        else -> println("Invalid option")
    }
}

fun printNotes(notes: List<Note>) {
    println("Notes found: ${notes.size}")
    for (note in notes) {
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

    val priority = readValidated("Priority (1-5): ", ::parsePriority) ?: return
    val category = readValidated("Category (${noteCategories.joinToString()}): ") {
        parseCategory(it)
    } ?: return
    val status = readValidated("Status (TODO, DOING, DONE): ", ::parseStatus) ?: return
    print("Tags (comma-separated, optional): ")
    val tags = parseTags(readlnOrNull() ?: return)

    print("Is archived (y/n): ")
    val archived = readlnOrNull()?.trim()?.lowercase() in listOf("y", "yes", "true")
    val updated = Note(id, title, body, priority, category, archived, status, tags)
    println(if (noteService.updateNote(id, updated)) "Updated" else "Not found")
}

fun archiveNote() {
    val active = noteService.getActiveNotes()
    printNotes(active)
    if (active.isEmpty()) return
    print("Enter ID to archive: ")
    val id = readlnOrNull()?.trim()?.toIntOrNull()
    if (id == null) {
        println("Invalid note ID")
        return
    }
    println(if (noteService.archiveNote(id)) "Archived" else "Note missing or already archived")
}

fun save() {
    try {
        noteService.store()
        println("Notes saved")
    } catch (error: Exception) {
        System.err.println("Could not save notes: ${error.message}")
    }
}

fun load() {
    try {
        noteService.load()
        println("Notes loaded")
    } catch (error: Exception) {
        System.err.println("Could not load notes: ${error.message}")
    }
}

fun searchNotes() {
    print("Search title or body: ")
    val query = readlnOrNull()?.trim().orEmpty()
    val results = if (query.isBlank()) emptyList() else noteService.searchNotesByContent(query)
    if (results.isEmpty()) {
        println("No notes found")
    } else {
        printNotes(results)
    }
}

private fun <T : Any> readValidated(prompt: String, parse: (String) -> T?): T? {
    while (true) {
        print(prompt)
        val input = readlnOrNull() ?: return null
        val value = parse(input)
        if (value != null) return value
        println("Invalid value. Please try again.")
    }
}
