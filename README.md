# Smart Library Management System

A desktop library management application built with **Java Swing**. The application provides a graphical interface for maintaining book records and tracking issue/return status, with data stored in a CSV file.

## Features

- Add and delete book records
- Search by book ID or title
- Issue available books to students
- Return issued books
- Save and reload records using CSV file handling
- Display book information through a Swing GUI

## Tech Stack

- Java
- Java Swing
- Object-Oriented Programming
- ArrayList collections
- File I/O and CSV persistence

## Project Structure

| File | Responsibility |
|---|---|
| `Book.java` | Book data model and CSV conversion |
| `LibraryManager.java` | Book operations and file persistence |
| `LibraryUI.java` | Desktop user interface |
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

The application reads and writes its `books.csv` data file in the working directory.

## Demo

A screen-recording demo is available in the [demo folder](demo/).

## Notes

This is a lightweight desktop project intended to demonstrate Java fundamentals, Swing UI development, collections, and file handling. The CSV format is simple; book titles or author names containing commas are not currently escaped.

## Author

**Rajya Lakshmi Kollipara**
