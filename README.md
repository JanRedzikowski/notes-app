# Notes App

A simple console application for creating and managing notes, written in Kotlin.

## Features

- Add a new note with a title, body, priority, and category
- List all notes
- Update an existing note
- Delete a note
- Archive active notes by ID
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

Run `./gradlew test` (`gradlew.bat test` on Windows). The JUnit 5 suite covers adding, listing, deleting, updating, finding, counting, and archiving notes.

## Usage

When the app starts, a menu is shown. Enter the number for the action you want:

1. Add a note
2. List notes
3. Update a note
4. Delete a note
5. Archive a note
6. Show note counts
0. Exit

## Project Structure

```
src/main/kotlin/ie/setu/
├── Main.kt          # Menu and app entry point
├── model/
│   └── Note.kt      # Note data class
└── utils/
    └── UserInput.kt # Helpers for reading user input
```

## Author
Jan Redzikowski
