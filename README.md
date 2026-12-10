# Notes App

A simple console application for creating and managing notes, written in Kotlin.

## Features

- Add a note with a title, body, priority, category, status, and optional tags
- Search titles and bodies using case-insensitive partial matching
- List all, active, or archived notes, or filter by category or priority. Each report shows its result count.
- Update an existing note
- Delete a note
- Choose an active note by ID and archive it
- Save and load notes as JSON or XML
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

Enter `0` to exit. When adding or updating a note, pick a priority from 1–5 and a category from Home, College, Work, Social, or Hobbies. Enter tags as a comma-separated list. Older saved notes load with `TODO` and empty tags. Saving writes `notes.json` in the working directory. Loading replaces the current list with the saved notes and preserves their IDs. To use XML, change the service setup in `Main.kt` to `NoteService(XMLSerializer(File("notes.xml")))`.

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
