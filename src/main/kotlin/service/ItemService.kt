package ie.setu.service

import ie.setu.model.Item

class ItemService {
    private val items = ArrayList<Item>()
    private var nextId = 0L

    fun addItem(item: Item): Item {
        check(nextId <= Int.MAX_VALUE) { "No item IDs are available" }
        val added = item.copy(id = nextId++.toInt())
        items.add(added)
        return added.copy()
    }

    fun getItems(): List<Item> = items.map { it.copy() }

    fun findItemById(id: Int): Item? = items.find { it.id == id }?.copy()

    fun searchItemsByDescription(description: String): List<Item> =
        items.filter { it.description.contains(description, ignoreCase = true) }.map { it.copy() }

    fun numberOfItems(): Int = items.size

    fun numberOfCompletedItems(): Int = items.count { it.isCompleted }

    fun numberOfIncompleteItems(): Int = numberOfItems() - numberOfCompletedItems()

    fun completeItem(id: Int): Boolean {
        val item = items.find { it.id == id && !it.isCompleted } ?: return false
        item.isCompleted = true
        return true
    }

    internal fun load(savedItems: Array<Item>) {
        val ids = HashSet<Int>()
        for (item in savedItems) {
            require(item.id >= 0 && ids.add(item.id)) { "Invalid or duplicate item ID: ${item.id}" }
        }
        nextId = maxOf(nextId, (ids.maxOrNull() ?: -1).toLong() + 1)
        items.clear()
        items.addAll(savedItems.map { it.copy() })
    }
}
