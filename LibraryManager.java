import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Coordinates library operations and persists book records in books.csv. */
public class LibraryManager {

    private final List<Book> books = new ArrayList<>();
    private final Path dataFile;

    public LibraryManager() {
        this(Paths.get("books.csv"));
    }

    // Package-private constructor makes it possible to use a temporary file in tests.
    LibraryManager(Path dataFile) {
        this.dataFile = dataFile;
        loadBooks();
    }

    /** Adds a book unless its ID is already present. */
    public boolean addBook(Book book) {
        if (book == null || findById(book.getBookId()) != null) {
            return false;
        }
        books.add(book);
        saveBooks();
        return true;
    }

    /** Deletes a book by ID and reports whether a record was removed. */
    public boolean deleteBook(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        boolean removed = books.removeIf(book -> book.getBookId().equalsIgnoreCase(id.trim()));
        if (removed) {
            saveBooks();
        }
        return removed;
    }

    /** Searches by exact ID first, then by a case-insensitive title fragment. */
    public Book searchBook(String key) {
        if (key == null || key.trim().isEmpty()) {
            return null;
        }
        String query = key.trim();
        Book byId = findById(query);
        if (byId != null) {
            return byId;
        }

        String normalizedQuery = query.toLowerCase(Locale.ROOT);
        for (Book book : books) {
            if (book.getTitle().toLowerCase(Locale.ROOT).contains(normalizedQuery)) {
                return book;
            }
        }
        return null;
    }

    public boolean issueBook(String id, String student) {
        if (student == null || student.trim().isEmpty()) {
            return false;
        }
        Book book = findById(id);
        if (book == null || book.isIssued()) {
            return false;
        }
        book.setIssued(true);
        book.setIssuedTo(student);
        saveBooks();
        return true;
    }

    public boolean returnBook(String id) {
        Book book = findById(id);
        if (book == null || !book.isIssued()) {
            return false;
        }
        book.setIssued(false);
        saveBooks();
        return true;
    }

    /** Returns a snapshot so callers cannot add/remove internal records directly. */
    public ArrayList<Book> getBooks() {
        return new ArrayList<>(books);
    }

    private Book findById(String id) {
        if (id == null) {
            return null;
        }
        for (Book book : books) {
            if (book.getBookId().equalsIgnoreCase(id.trim())) {
                return book;
            }
        }
        return null;
    }

    private void saveBooks() {
        try (BufferedWriter writer = Files.newBufferedWriter(dataFile, StandardCharsets.UTF_8)) {
            for (Book book : books) {
                writer.write(book.toCSV());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Unable to save library data to " + dataFile + ": " + e.getMessage());
        }
    }

    private void loadBooks() {
        if (!Files.exists(dataFile)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(dataFile, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    Book book = Book.fromCSV(line);
                    if (findById(book.getBookId()) == null) {
                        books.add(book);
                    } else {
                        System.err.println("Skipping duplicate book ID at line " + lineNumber + ".");
                    }
                } catch (IllegalArgumentException e) {
                    System.err.println("Skipping invalid books.csv line " + lineNumber + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Unable to load library data from " + dataFile + ": " + e.getMessage());
        }
    }
}