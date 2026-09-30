package ie.setu.model

import ie.setu.addNote
import ie.setu.listNotes
import ie.setu.deleteNote
import ie.setu.updateNote


data class Note(
    var id: Int,
    var title : String,
    var body: String,
    var priority: Int,
    var category: String,
    var isArchived: Boolean
)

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
    return readlnOrNull()?.toIntOrNull() ?: -1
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
            -1 -> println("Exiting App")
            else -> println("Invalid Option")
        }
    } while (input != -1)
}
