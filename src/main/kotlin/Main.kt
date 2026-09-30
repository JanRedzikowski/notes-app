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

fun deleteNote() {
    print("Enter ID to delete: ")
    val id = readln().toInt()

    if (noteService.deleteNote(id)) {
        println("Deleted")
    } else {
        println("Not found")
    }
}

fun updateNote(){
    print("Enter ID to update: ")
    val id = readln().toInt()

    print("Title: ")
    val title = readlnOrNull() ?: ""

    print("Body: ")
    val body = readlnOrNull() ?: ""

    print("Priority (1-5): ")
    val priority = readlnOrNull()?.toIntOrNull() ?: 1

    print("Category: ")
    val category = readlnOrNull() ?:""

    print("Is archived (y/n): ")
    val isArchived = when (readlnOrNull()?.lowercase()){
        "y", "yes" -> true
        else -> false
    }

    val updated = Note(id, title, body, priority, category, isArchived)

    if (noteService.updateNote(id, updated)) {
        println("Updated")
    } else {
        println("Not Found")
    }
}