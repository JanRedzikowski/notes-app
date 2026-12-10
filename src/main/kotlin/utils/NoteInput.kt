package ie.setu.utils

import ie.setu.model.NoteStatus

val noteCategories = listOf("Home", "College", "Work", "Social", "Hobbies")

fun parsePriority(input: String): Int? = input.trim().toIntOrNull()?.takeIf { it in 1..5 }

fun parseCategory(input: String): String? = noteCategories.find { it.equals(input.trim(), ignoreCase = true) }

fun parseStatus(input: String): NoteStatus? = NoteStatus.entries.find { it.name.equals(input.trim(), ignoreCase = true) }

fun parseTags(input: String): List<String> =
    input
        .split(',')
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinctBy { it.lowercase() }
