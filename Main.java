
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * UI layer: menu loop, input reading and validation.
 */
public class Main {
    private static final String FILE_PATH = "students.txt";
    private static final Scanner sc = new Scanner(System.in);
    private static final StudentManager manager =
            new StudentManager(FileHandler.load(FILE_PATH));

    public static void main(String[] args) {
        System.out.println(manager.getAll().size() + " students loaded from "
        + new java.io.File(FILE_PATH).getAbsolutePath());
        int choice = -1;
        try {
            do {
                printMenu();
                choice = readInt("Enter choice: ");
                switch (choice) {
                    case 1 -> addStudent();
                    case 2 -> viewAll();
                    case 3 -> searchStudent();
                    case 4 -> updateStudent();
                    case 5 -> deleteStudent();
                    case 6 -> showTopper();
                    case 7 -> showAverage();
                    case 0 -> { }
                    default -> System.out.println("Invalid choice. Pick 0-7.");
                }
            } while (choice != 0);
        } catch (NoSuchElementException e) {
            System.out.println("\nInput ended unexpectedly.");
        }
        FileHandler.save(manager.getAll(), FILE_PATH);
        System.out.println("Data saved. Goodbye!");
    }

    // ---------- Menu actions ----------

    private static void printMenu() {
        System.out.println("\n===== STUDENT MANAGEMENT SYSTEM =====");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student");
        System.out.println("4. Update Student");
        System.out.println("5. Delete Student");
        System.out.println("6. Show Topper");
        System.out.println("7. Show Class Average");
        System.out.println("0. Save & Exit");
    }

    private static void addStudent() {
        int id = readInt("Enter ID: ");
        if (manager.findById(id) != null) {
            System.out.println("A student with ID " + id + " already exists.");
            return;
        }
        String name = readText("Enter name: ");
        String course = readText("Enter course: ");
        double marks = readMarks("Enter marks (0-100): ");
        manager.addStudent(new Student(id, name, course, marks));
        System.out.println("Student added.");
    }

    private static void viewAll() {
        List<Student> all = manager.getAll();
        if (all.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        printHeader();
        all.forEach(System.out::println);
        System.out.println("Total: " + all.size());
    }

    private static void searchStudent() {
        System.out.println("1. Search by ID\n2. Search by name");
        int opt = readInt("Choose: ");
        if (opt == 1) {
            Student s = manager.findById(readInt("Enter ID: "));
            if (s == null) {
                System.out.println("ID not found.");
            } else {
                printHeader();
                System.out.println(s);
            }
        } else if (opt == 2) {
            List<Student> found = manager.searchByName(readText("Enter name or part of it: "));
            if (found.isEmpty()) {
                System.out.println("No match found.");
            } else {
                printHeader();
                found.forEach(System.out::println);
            }
        } else {
            System.out.println("Invalid option.");
        }
    }

    private static void updateStudent() {
        int id = readInt("Enter ID to update: ");
        Student s = manager.findById(id);
        if (s == null) {
            System.out.println("ID not found.");
            return;
        }
        System.out.println("Current record:");
        printHeader();
        System.out.println(s);
        System.out.println("(Press Enter to keep the current value)");

        String name = readOptionalText("New name [" + s.getName() + "]: ", s.getName());
        String course = readOptionalText("New course [" + s.getCourse() + "]: ", s.getCourse());
        double marks = readOptionalMarks("New marks [" + s.getMarks() + "]: ", s.getMarks());

        manager.updateStudent(id, name, course, marks);
        System.out.println("Student updated.");
    }

    private static void deleteStudent() {
        int id = readInt("Enter ID to delete: ");
        Student s = manager.findById(id);
        if (s == null) {
            System.out.println("ID not found.");
            return;
        }
        System.out.print("Delete " + s.getName() + "? (y/n): ");
        if (sc.nextLine().trim().equalsIgnoreCase("y")) {
            manager.deleteStudent(id);
            System.out.println("Student deleted.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    private static void showTopper() {
        List<Student> toppers = manager.getToppers();
        if (toppers.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        System.out.println(toppers.size() == 1 ? "Topper:" : "Toppers (tie):");
        printHeader();
        toppers.forEach(System.out::println);
    }

    private static void showAverage() {
        if (manager.getAll().isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        System.out.printf("Class average: %.2f%n", manager.getAverage());
    }

    private static void printHeader() {
        System.out.printf("%-6s %-20s %-10s %7s   %s%n", "ID", "Name", "Course", "Marks", "Grade");
        System.out.println("-".repeat(56));
    }

    // ---------- Input helpers (all validation lives here) ----------

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readMarks(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double m = Double.parseDouble(sc.nextLine().trim());
                if (m >= 0 && m <= 100) return m;
                System.out.println("Marks must be between 0 and 100.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = sc.nextLine().trim();
            if (text.isEmpty()) {
                System.out.println("This field can't be empty.");
            } else if (text.contains(",")) {
                System.out.println("Commas are not allowed (they break the save file).");
            } else {
                return text;
            }
        }
    }

    /** Enter = keep old value. */
    private static String readOptionalText(String prompt, String current) {
        while (true) {
            System.out.print(prompt);
            String text = sc.nextLine().trim();
            if (text.isEmpty()) return current;
            if (!text.contains(",")) return text;
            System.out.println("Commas are not allowed.");
        }
    }

    /** Enter = keep old value. */
    private static double readOptionalMarks(String prompt, double current) {
        while (true) {
            System.out.print(prompt);
            String text = sc.nextLine().trim();
            if (text.isEmpty()) return current;
            try {
                double m = Double.parseDouble(text);
                if (m >= 0 && m <= 100) return m;
                System.out.println("Marks must be between 0 and 100.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}