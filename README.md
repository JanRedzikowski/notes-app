# Notes App

A simple console application for creating and managing notes, written in Kotlin.

## Features

- Add a note with a title, body, priority, category, status, and optional tags
- Search titles and bodies using case-insensitive partial matching
- List all, active, or archived notes, or filter by category or priority. Each report shows its result count.
- Update an existing note
- Delete a note
- Choose an active note by ID and archive it
- Add, search, complete and report on items
- Link shared items to notes without duplicating a note-item pair
- Save and load notes, items and their links as JSON or XML
- Look up notes by ID in the service
- Count total, active and archived notes, and count by category or priority in the service

## Note Structure

Each note contains:

| Field      | Type    | Description                  |
|------------|---------|------------------------------|
| id         | Int     | Unique identifier            |
| title      | String  | Short title of the note      |
| body       | String  | Main content of the note     |
| priority   | Int     | Priority level of the note   |
| category   | String  | Category the note belongs to |
| isArchived | Boolean | Whether the note is archived |
| status | NoteStatus | `TODO`, `DOING`, or `DONE` |
| tags | List<String> | Optional labels |

## Requirements

- JDK 25
- Kotlin
- Gradle (wrapper included)

## Getting Started

1. Clone the repository:

```bash
   git clone https://github.com/JanRedzikowski/notes-app.git
   cd notes-app
```

2. Run `Main.kt` in IntelliJ.

## Tests

Run `./gradlew test` (`gradlew.bat test` on Windows). The JUnit 5 suite covers adding, listing, deleting, updating, finding, counting, archiving notes, filtered reports, and JSON/XML round trips.

## Gradle lab

Use `gradlew.bat` in Windows PowerShell or `./gradlew` on macOS and Linux.

| Task | Result |
| --- | --- |
| `clean` | Removes the generated `build/` directory |
| `assemble` | Builds the archives in `build/libs/` |
| `test` | Runs JUnit and generates the [test report](build/reports/tests/test/index.html), XML in `build/test-results/test/`, and [JaCoCo coverage](build/reports/jacoco/test/html/index.html) |
| `check` | Runs automated verification, including tests and lint |
| `dokkaGeneratePublicationHtml` | Builds the [KDoc site](build/dokka/html/index.html) |
| `ktlintCheck` | Checks Kotlin formatting and reports findings under `build/reports/ktlint/` |
| `ktlintFormat` | Applies formatting fixes where possible |

From the repository root, build and run the standalone JAR with JDK 25:

```powershell
.\gradlew.bat assemble
java -jar build/libs/notes-app-1.0.jar
```

The generated `build/classes/` folder contains compiled JVM bytecode. The `build/kotlin/` folder contains Kotlin compiler task outputs and caches.

## Usage

When the app starts, a menu is shown. Enter the number for the action you want:

1. Add a note
2. List notes
3. Update a note
4. Delete a note
5. Archive a note
6. Save notes
7. Load notes
8. Search note contents
9. Item menu
10. Add an item to a note
11. View items for a note

Enter `0` to exit. When adding or updating a note, pick a priority from 1–5 and a category from Home, College, Work, Social, or Hobbies. Enter tags as a comma-separated list. Older saved notes load with `TODO` and empty tags. Saving writes `notes.json`, `items.json` and `note-items.json` in the working directory. Loading restores all three collections and preserves their IDs and links. Copies from earlier labs that have only a notes file still load. To use XML, change `NotesFormat.JSON` to `NotesFormat.XML` in `Main.kt`. Each link stores a note ID and an item ID. A shared item has one completion status across all its notes.

## Project Structure

```
src/main/kotlin/
├── Main.kt       # Console menus and app entry point
├── model/       # Note data class
├── persistence/ # JSON and XML serializers
├── service/     # Note management and reports
└── utils/       # Console input helpers
```

## Author
Jan Redzikowski
