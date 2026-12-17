import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Swing frontend. Reuses Student, StudentManager and FileHandler unchanged,
 * and reads/writes the same students.txt as the console version.
 * Changes are saved to the file immediately.
 */
public class StudentGUI extends JFrame {
    private static final String FILE_PATH = "students.txt";

    private final StudentManager manager =
            new StudentManager(FileHandler.load(FILE_PATH));

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Course", "Marks", "Grade"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField searchField = new JTextField(18);
    private final JTextField idField = new JTextField(6);
    private final JTextField nameField = new JTextField(12);
    private final JTextField courseField = new JTextField(8);
    private final JTextField marksField = new JTextField(6);
    private final JLabel statsLabel = new JLabel(" ");

    public StudentGUI() {
        super("Student Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(760, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ----- Top: search -----
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search (name or ID):"));
        top.add(searchField);
        JButton clearSearch = new JButton("Show All");
        top.add(clearSearch);
        add(top, BorderLayout.NORTH);

        // ----- Center: table -----
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ----- Bottom: form, buttons, stats -----
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("ID:"));      form.add(idField);
        form.add(new JLabel("Name:"));    form.add(nameField);
        form.add(new JLabel("Course:"));  form.add(courseField);
        form.add(new JLabel("Marks:"));   form.add(marksField);

        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update Selected");
        JButton deleteBtn = new JButton("Delete Selected");
        JButton clearBtn = new JButton("Clear Form");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(clearBtn);

        JPanel bottom = new JPanel(new GridLayout(3, 1));
        bottom.add(form);
        bottom.add(buttons);
        bottom.add(statsLabel);
        add(bottom, BorderLayout.SOUTH);

        // ----- Events -----
        addBtn.addActionListener(e -> addStudent());
        updateBtn.addActionListener(e -> updateStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        clearBtn.addActionListener(e -> clearForm());
        clearSearch.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });
        searchField.addActionListener(e -> refreshTable());  // Enter key searches
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = table.getSelectedRow();
            if (row < 0) return;
            idField.setText(String.valueOf(model.getValueAt(row, 0)));
            nameField.setText(String.valueOf(model.getValueAt(row, 1)));
            courseField.setText(String.valueOf(model.getValueAt(row, 2)));
            marksField.setText(String.valueOf(model.getValueAt(row, 3)));
            idField.setEnabled(false);   // ID can't change when editing
        });

        refreshTable();
    }

    // ---------- Actions ----------

    private void addStudent() {
        try {
            int id = parseId();
            if (manager.findById(id) != null) {
                error("A student with ID " + id + " already exists.");
                return;
            }
            manager.addStudent(new Student(id, parseText(nameField, "Name"),
                    parseText(courseField, "Course"), parseMarks()));
            save();
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void updateStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            error("Select a student in the table first.");
            return;
        }
        try {
            int id = (int) model.getValueAt(row, 0);
            manager.updateStudent(id, parseText(nameField, "Name"),
                    parseText(courseField, "Course"), parseMarks());
            save();
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void deleteStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            error("Select a student in the table first.");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        String name = String.valueOf(model.getValueAt(row, 1));
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete " + name + " (ID " + id + ")?", "Confirm delete",
                JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            manager.deleteStudent(id);
            save();
            clearForm();
            refreshTable();
        }
    }

    // ---------- Helpers ----------

    private void refreshTable() {
        String query = searchField.getText().trim();
        List<Student> shown;
        if (query.isEmpty()) {
            shown = manager.getAll();
        } else {
            shown = new ArrayList<>(manager.searchByName(query));
            try {
                Student byId = manager.findById(Integer.parseInt(query));
                if (byId != null && !shown.contains(byId)) shown.add(byId);
            } catch (NumberFormatException ignored) { }
        }

        model.setRowCount(0);
        for (Student s : shown) {
            model.addRow(new Object[]{s.getId(), s.getName(), s.getCourse(),
                    s.getMarks(), s.getGrade()});
        }
        updateStats();
    }

    private void updateStats() {
        List<Student> all = manager.getAll();
        if (all.isEmpty()) {
            statsLabel.setText("No students yet.");
            return;
        }
        StringBuilder toppers = new StringBuilder();
        for (Student s : manager.getToppers()) {
            if (toppers.length() > 0) toppers.append(", ");
            toppers.append(s.getName());
        }
        statsLabel.setText(String.format("Total: %d   |   Class average: %.2f   |   Topper: %s (%.1f)",
                all.size(), manager.getAverage(), toppers,
                manager.getToppers().get(0).getMarks()));
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        courseField.setText("");
        marksField.setText("");
        idField.setEnabled(true);
        table.clearSelection();
    }

    private int parseId() {
        try {
            return Integer.parseInt(idField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID must be a whole number.");
        }
    }

    private double parseMarks() {
        try {
            double m = Double.parseDouble(marksField.getText().trim());
            if (m < 0 || m > 100) throw new NumberFormatException();
            return m;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Marks must be a number between 0 and 100.");
        }
    }

    private String parseText(JTextField field, String label) {
        String text = field.getText().trim();
        if (text.isEmpty()) throw new IllegalArgumentException(label + " can't be empty.");
        if (text.contains(",")) throw new IllegalArgumentException(label + " can't contain commas.");
        return text;
    }

    private void save() {
        FileHandler.save(manager.getAll(), FILE_PATH);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { }
            new StudentGUI().setVisible(true);
        });
    }
}