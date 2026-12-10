package ie.setu.service

import ie.setu.model.Item
import ie.setu.model.NoteItem
import ie.setu.persistence.JSONSerializer
import ie.setu.persistence.Serializer
import ie.setu.persistence.XMLSerializer
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

enum class NotesFormat(
    val extension: String,
) {
    JSON("json"),
    XML("xml"),
    ;

    fun serializer(file: File): Serializer =
        when (this) {
            JSON -> JSONSerializer(file)
            XML -> XMLSerializer(file)
        }
}

class NotesWorkspace(
    private val directory: File,
    private val format: NotesFormat,
) {
    val notes = NoteService(format.serializer(file("notes")))
    val items = ItemService()
    val noteItems = NoteItemService(notes, items)

    fun deleteNote(id: Int): Boolean {
        if (!notes.deleteNote(id)) return false
        noteItems.removeLinksForNote(id)
        return true
    }

    fun store() {
        val data =
            linkedMapOf(
                file("notes") to notes.getNotes().toTypedArray(),
                file("items") to items.getItems().toTypedArray(),
                file("note-items") to noteItems.getLinks().toTypedArray(),
            )
        val stagedDirectory = Files.createTempDirectory(directory.toPath(), ".notes-save-").toFile()
        val replaced = mutableListOf<File>()
        try {
            for ((target, values) in data) {
                val staged = File(stagedDirectory, target.name)
                format.serializer(staged).write(values)
                if (target.exists()) target.copyTo(File(stagedDirectory, "${target.name}.backup"))
            }
            for (target in data.keys) {
                move(File(stagedDirectory, target.name), target)
                replaced.add(target)
            }
        } catch (error: Exception) {
            for (target in replaced.asReversed()) {
                try {
                    val backup = File(stagedDirectory, "${target.name}.backup")
                    if (backup.exists()) move(backup, target) else Files.deleteIfExists(target.toPath())
                } catch (rollbackError: Exception) {
                    error.addSuppressed(rollbackError)
                }
            }
            if (error.suppressed.isNotEmpty()) {
                throw IllegalStateException("Could not restore the previous save. Backups: $stagedDirectory", error)
            }
            stagedDirectory.deleteRecursively()
            throw error
        }
        stagedDirectory.deleteRecursively()
    }

    fun load(): NotesWorkspace {
        val replacement = NotesWorkspace(directory, format)
        replacement.notes.load()
        val itemFile = file("items")
        val linkFile = file("note-items")
        // A save from before the items lab contains only the notes file.
        if (!itemFile.exists() && !linkFile.exists()) return replacement
        require(itemFile.isFile && linkFile.isFile) { "The item and note-item files must both exist" }
        replacement.items.load(format.serializer(itemFile).read(Array<Item>::class.java))
        replacement.noteItems.load(format.serializer(linkFile).read(Array<NoteItem>::class.java))
        return replacement
    }

    private fun file(name: String): File = File(directory, "$name.${format.extension}")

    private fun move(
        source: File,
        target: File,
    ) {
        Files.move(source.toPath(), target.toPath(), ATOMIC_MOVE, REPLACE_EXISTING)
    }
}
