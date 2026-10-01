# Notes App

A simple console application for creating and managing notes, written in Kotlin.

## Features

- Add a new note with a title, body, priority, and category
- List all notes
- Update an existing note
- Delete a note
- Mark notes as archived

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

- JDK 17 or later
- Kotlin
- Gradle (wrapper included)

## Getting Started

1. Clone the repository:

```bash
   git clone https://github.com/<your-username>/<your-repo>.git
   cd <your-repo>
```

2. Build and run:

```bash
   ./gradlew run
```

   (On Windows use `gradlew.bat run`.)

## Usage

When the app starts, a menu is shown. Enter the number for the action you want:

1. Add a note
2. List notes
3. Update a note
4. Delete a note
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
