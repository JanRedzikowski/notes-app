package ie.setu.model

import ie.setu.addNote
import ie.setu.deleteNote
import ie.setu.listNotes
import ie.setu.updateNote
import ie.setu.utils.UserInput

data class Note(
    var id: Int,
    var title : String,
    var body: String,
    var priority: Int,
    var category: String,
    var isArchived: Boolean
)


