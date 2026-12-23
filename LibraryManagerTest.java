import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Lightweight regression tests for LibraryManager.
 * Run with: java -cp out LibraryManagerTest
 */
public class LibraryManagerTest {

    public static void main(String[] args) throws Exception {
        Path tempDirectory = Files.createTempDirectory("library-manager-test");
        Path dataFile = tempDirectory.resolve("books.csv");

        try {
            LibraryManager library = new LibraryManager(dataFile);
            Book specialTitleBook = new Book("B101", "Java, \"The Complete Guide\"", "James");

            check(library.addBook(specialTitleBook), "A new book should be added.");
            check(!library.addBook(new Book("b101", "Duplicate", "Someone")),
                    "Duplicate IDs should be rejected without regard to case.");
            check(library.searchBook("B101") != null, "Search by exact ID should work.");
            check(library.searchBook("complete guide") != null,
                    "Search by a case-insensitive title fragment should work.");
            check(library.getBooks().size() == 1, "The library should contain one book.");

            check(library.issueBook("B101", "Raji"), "An available book should be issued.");
            check(!library.issueBook("B101", "Another Student"),
                    "An already-issued book should not be issued again.");
            check(!library.issueBook("B101", " "),
                    "A book should not be issued to a blank student name.");

            LibraryManager reloaded = new LibraryManager(dataFile);
            Book loadedBook = reloaded.searchBook("B101");
            check(loadedBook != null, "Saved books should load from CSV.");
            check(loadedBook.isIssued(), "Issue status should persist after reload.");
            check("Raji".equals(loadedBook.getIssuedTo()), "Student name should persist after reload.");
            check("Java, \"The Complete Guide\"".equals(loadedBook.getTitle()),
                    "CSV commas and quotation marks should round-trip correctly.");

            check(reloaded.returnBook("B101"), "An issued book should be returnable.");
            check(!reloaded.returnBook("B101"), "An available book should not be returned twice.");
            check(reloaded.searchBook("missing") == null, "A missing book should not be found.");

            check(reloaded.deleteBook("b101"), "A book should be deletable by case-insensitive ID.");
            check(!reloaded.deleteBook("B101"), "Deleting the same book twice should report false.");
            check(reloaded.getBooks().isEmpty(), "The deleted book should no longer be listed.");

            System.out.println("All LibraryManager tests passed.");
        } finally {
            Files.deleteIfExists(dataFile);
            Files.deleteIfExists(tempDirectory);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
