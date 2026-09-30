package ie.setu

import ie.setu.model.runMenu
import ie.setu.model.Note
import ie.setu.service.NoteService

val noteService = NoteService()

fun main(){
    runMenu()
}

fun addNote(){
    print("Title: ")
    val title = readlnOrNull() ?: ""

    print("Body: ")
    val body = readlnOrNull() ?: ""

    print("Priority (1-5): ")
    val priority = readlnOrNull()?.toIntOrNull() ?: 1

    print("Category: ")
    val category = readlnOrNull() ?: ""

    noteService.addNote(
        Note(0, title, body, priority, category, false)
    )
}

fun listNotes(){
    println(noteService.getNotes())
}