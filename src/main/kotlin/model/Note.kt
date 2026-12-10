package ie.setu.model


data class Note(
    var id: Int = 0,
    var title: String = "",
    var body: String = "",
    var priority: Int = 0,
    var category: String = "",
    var isArchived: Boolean = false,
    var status: NoteStatus = NoteStatus.TODO,
    var tags: List<String> = emptyList()
) {
    override fun toString(): String {
        return """
            Title: $title
            Body: $body
            Priority: $priority
            Category: $category
            Archived: $isArchived
            Status: $status
            Tags: ${tags.joinToString(", ").ifEmpty { "None" }}
        """.trimIndent()
    }
}

enum class NoteStatus {
    TODO, DOING, DONE
}
