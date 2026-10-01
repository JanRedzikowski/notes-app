package ie.setu

import ie.setu.model.Note
import ie.setu.service.NoteService
import ie.setu.utils.UserInput
import ie.setu.utils.readNextInt
import io.github.oshai.kotlinlogging.KotlinLogging


val noteService = NoteService()

private val logger = KotlinLogging.logger {}


fun main(){
    logger.info {"Notes App Started"}
    logger.info {"Notes App Stopped"}
    runMenu()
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
    println(noteService.getNotes())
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
    fun readNextBoolean(): Boolean {
        return when (readlnOrNull()?.lowercase()) {
            "y", "yes", "true" -> true
            else -> false
        }

        val updated = Note(id, title, body, priority, category, readNextBoolean())

        if (noteService.updateNote(id, updated)) {
            println("Updated")
        } else {
            println("Not Found")
        }

        fun readNextLine(prompt: String = ""): String {
            print(prompt)
            return readln()
        }

        fun readNextChar(prompt: String = ""): Char {
            while (true) {
                print(prompt)
                val input = readln().trim()

                if (input.length == 1) {
                    return input[0]
                }
            }

            println("Please enter exactly one character!")
        }
    }
}

