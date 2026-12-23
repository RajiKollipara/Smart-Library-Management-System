import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Represents a book and its current issue status in the library. */
public class Book implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String bookId;
    private final String title;
    private final String author;
    private boolean issued;
    private String issuedTo;

    public Book(String bookId, String title, String author) {
        this.bookId = requireText(bookId, "Book ID");
        this.title = requireText(title, "Title");
        this.author = requireText(author, "Author");
        this.issued = false;
        this.issuedTo = "";
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public boolean isIssued() { return issued; }
    public String getIssuedTo() { return issuedTo; }

    public void setIssued(boolean issued) {
        this.issued = issued;
        if (!issued) {
            this.issuedTo = "";
        }
    }

    public void setIssuedTo(String name) {
        this.issuedTo = name == null ? "" : name.trim();
    }

    public Object[] toTableRow() {
        return new Object[] {
            bookId,
            title,
            author,
            issued ? "Issued" : "Available",
            issuedTo
        };
    }

    /** Serializes fields as CSV, quoting commas and quotes; line breaks are normalized to spaces. */
    public String toCSV() {
        return String.join(",",
            escapeCsv(bookId),
            escapeCsv(title),
            escapeCsv(author),
            escapeCsv(Boolean.toString(issued)),
            escapeCsv(issuedTo));
    }

    private static String escapeCsv(String value) {
        String safe = value == null ? "" : value.replace('\r', ' ').replace('\n', ' ');
        if (safe.contains(",") || safe.contains("\"")) {
            return "\"" + safe.replace("\"", "\"\"") + "\"";
        }
        return safe;
    }

    /** Parses one CSV record, including fields containing commas or quotes. */
    public static Book fromCSV(String line) {
        List<String> fields = parseCsv(line);
        if (fields.size() != 5) {
            throw new IllegalArgumentException("Expected 5 CSV fields but found " + fields.size());
        }

        Book book = new Book(fields.get(0), fields.get(1), fields.get(2));
        String issuedValue = fields.get(3).trim();
        if (!"true".equalsIgnoreCase(issuedValue) && !"false".equalsIgnoreCase(issuedValue)) {
            throw new IllegalArgumentException("Invalid issued status: " + issuedValue);
        }
        book.setIssued(Boolean.parseBoolean(issuedValue));
        if (book.isIssued()) {
            book.setIssuedTo(fields.get(4));
        }
        return book;
    }

    private static List<String> parseCsv(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);
            if (current == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (current == ',' && !inQuotes) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(current);
            }
        }

        if (inQuotes) {
            throw new IllegalArgumentException("Unclosed quoted CSV field.");
        }
        fields.add(field.toString());
        return fields;
    }

    @Override
    public String toString() {
        return toCSV();
    }
}