# Smart Library Management System

[![Java CI](https://github.com/RajiKollipara/Smart-Library-Management-System/actions/workflows/java-ci.yml/badge.svg)](https://github.com/RajiKollipara/Smart-Library-Management-System/actions/workflows/java-ci.yml)

A desktop library management application built with **Java Swing**. It provides a graphical interface for maintaining book records and tracking issue/return status, with records persisted locally in a CSV file.

## Features

- Add books with required-field validation
- Prevent duplicate book IDs (case-insensitive)
- Delete books by ID
- Search books by ID or a title fragment
- Issue available books to a student
- Return issued books
- View book records and issue status in a non-editable table
- Select a table row to load its details into the form
- Save and reload records using UTF-8 CSV file handling
- Quote CSV values containing commas or quotation marks; normalize line breaks to spaces
- Skip malformed CSV records with a diagnostic message instead of stopping the entire load

## Tech Stack

- Java
- Java Swing
- Object-Oriented Programming
- ArrayList / List collections
- File I/O and CSV persistence

## Project Structure

| File | Responsibility |
|---|---|
| `Book.java` | Book model, validation, table representation, CSV serialization/parsing |
| `LibraryManager.java` | Book operations, duplicate checking, and file persistence |
| `LibraryUI.java` | Swing desktop interface and user interactions |
| `Main.java` | Application entry point |

## Run Locally

You need a JDK installed.

1. Clone this repository.
2. Open a terminal in the project directory.
3. Compile the Java files:

   ```bash
   javac *.java
   ```

4. Start the application:

   ```bash
   java Main
   ```

The application reads and writes `books.csv` in the working directory. The file is created when the first book is added.

## Tests

A lightweight regression test program checks book creation, duplicate-ID rejection, ID/title search, issue/return behavior, CSV persistence (including commas and quotation marks), and deletion.

Run the tests locally after compiling:

```bash
java LibraryManagerTest
```

## Continuous Integration

A GitHub Actions workflow runs on pushes and pull requests targeting `main`. It sets up JDK 21, compiles the application and test source files, and runs `LibraryManagerTest` automatically.

## Data Format and Behavior

- Book IDs are treated as unique without regard to letter case.
- Search checks exact book ID first, then searches titles without regard to letter case.
- A book cannot be issued if it is already issued or if the student name is blank.
- Returning a book clears its issued-to value.
- CSV fields are escaped so commas and quotation marks in book details do not corrupt the stored records. Line breaks in field values are normalized to spaces so each book remains one CSV record.
- If an individual CSV row is malformed, it is skipped and a message is printed to the terminal.

## Current Scope

This is a lightweight, single-user desktop application intended to demonstrate Java fundamentals, Swing UI development, collections, input validation, and file persistence. It currently uses a local CSV file rather than a database or multi-user service.

## Author

**Rajya Lakshmi Kollipara**
