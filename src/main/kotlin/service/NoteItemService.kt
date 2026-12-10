package ie.setu.service

import ie.setu.model.NoteItem

class NoteItemService(
    private val notes: NoteService,
    private val items: ItemService,
) {
    private val noteItems = ArrayList<NoteItem>()

    fun addItemToNote(
        noteId: Int,
        itemId: Int,
    ): Boolean {
        val link = NoteItem(noteId, itemId)
        if (!referencesExist(link) || link in noteItems) return false
        return noteItems.add(link)
    }

    fun getItemIdsForNote(noteId: Int): List<Int> = noteItems.filter { it.noteId == noteId }.map { it.itemId }

    fun removeLinksForNote(noteId: Int) {
        noteItems.removeIf { it.noteId == noteId }
    }

    internal fun getLinks(): List<NoteItem> = noteItems.toList()

    internal fun load(savedLinks: Array<NoteItem>) {
        val unique = HashSet<NoteItem>()
        for (link in savedLinks) {
            require(referencesExist(link) && unique.add(link)) {
                "Invalid or duplicate link for note ${link.noteId} and item ${link.itemId}"
            }
        }
        noteItems.clear()
        noteItems.addAll(savedLinks)
    }

    private fun referencesExist(link: NoteItem): Boolean =
        notes.findNoteById(link.noteId) != null && items.findItemById(link.itemId) != null
}
