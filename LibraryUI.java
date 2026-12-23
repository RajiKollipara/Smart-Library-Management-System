import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class LibraryUI extends JFrame {

    private final LibraryManager manager = new LibraryManager();

    private final JTextField txtId = new JTextField();
    private final JTextField txtTitle = new JTextField();
    private final JTextField txtAuthor = new JTextField();
    private final JTextField txtStudent = new JTextField();

    private final JButton btnAdd = new JButton("Add Book");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnSearch = new JButton("Search");
    private final JButton btnIssue = new JButton("Issue");
    private final JButton btnReturn = new JButton("Return");

    private final DefaultTableModel model;
    private final JTable table;

    public LibraryUI() {
        setTitle("Smart Library Management System");
        setSize(850, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel input = new JPanel(new GridLayout(5, 2, 10, 10));
        input.setBorder(BorderFactory.createTitledBorder("Book Details"));

        input.add(new JLabel("Book ID"));
        input.add(txtId);
        input.add(new JLabel("Title"));
        input.add(txtTitle);
        input.add(new JLabel("Author"));
        input.add(txtAuthor);
        input.add(new JLabel("Student"));
        input.add(txtStudent);
        input.add(btnAdd);
        input.add(btnDelete);

        model = new DefaultTableModel(
            new String[] {"ID", "Title", "Author", "Status", "Student"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel bottom = new JPanel();
        bottom.add(btnSearch);
        bottom.add(btnIssue);
        bottom.add(btnReturn);

        add(input, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refreshTable();

        btnAdd.addActionListener(e -> addBook());
        btnDelete.addActionListener(e -> deleteBook());
        btnSearch.addActionListener(e -> searchBook());
        btnIssue.addActionListener(e -> issueBook());
        btnReturn.addActionListener(e -> returnBook());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.convertRowIndexToModel(table.getSelectedRow());
                txtId.setText(model.getValueAt(row, 0).toString());
                txtTitle.setText(model.getValueAt(row, 1).toString());
                txtAuthor.setText(model.getValueAt(row, 2).toString());
                txtStudent.setText(model.getValueAt(row, 4).toString());
            }
        });
    }

    private void addBook() {
        String id = txtId.getText().trim();
        String title = txtTitle.getText().trim();
        String author = txtAuthor.getText().trim();

        if (id.isEmpty() || title.isEmpty() || author.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter book ID, title, and author.");
            return;
        }

        try {
            boolean added = manager.addBook(new Book(id, title, author));
            if (!added) {
                JOptionPane.showMessageDialog(this, "A book with this ID already exists.");
                return;
            }
            refreshTable();
            clearFields();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid book details",
                JOptionPane.WARNING_MESSAGE);
        }
    }

    private void deleteBook() {
        if (!manager.deleteBook(txtId.getText())) {
            JOptionPane.showMessageDialog(this, "Enter an existing book ID to delete.");
            return;
        }
        refreshTable();
        clearFields();
    }

    private void searchBook() {
        Book book = manager.searchBook(txtId.getText());
        if (book == null) {
            JOptionPane.showMessageDialog(this, "Book not found. Search using its ID or title.");
            return;
        }

        txtId.setText(book.getBookId());
        txtTitle.setText(book.getTitle());
        txtAuthor.setText(book.getAuthor());
        txtStudent.setText(book.getIssuedTo());
        selectBookInTable(book.getBookId());
    }

    private void issueBook() {
        boolean issued = manager.issueBook(txtId.getText(), txtStudent.getText());
        JOptionPane.showMessageDialog(this,
            issued ? "Book issued successfully." : "Cannot issue. Check the book ID, availability, and student name.");
        refreshTable();
    }

    private void returnBook() {
        boolean returned = manager.returnBook(txtId.getText());
        JOptionPane.showMessageDialog(this,
            returned ? "Book returned successfully." : "Cannot return. Check the book ID and issue status.");
        refreshTable();
    }

    private void selectBookInTable(String bookId) {
        for (int row = 0; row < model.getRowCount(); row++) {
            if (bookId.equals(model.getValueAt(row, 0))) {
                int viewRow = table.convertRowIndexToView(row);
                table.setRowSelectionInterval(viewRow, viewRow);
                return;
            }
        }
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (Book book : manager.getBooks()) {
            model.addRow(book.toTableRow());
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtTitle.setText("");
        txtAuthor.setText("");
        txtStudent.setText("");
        table.clearSelection();
    }
}