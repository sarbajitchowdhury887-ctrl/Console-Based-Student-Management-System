import java.util.ArrayList;
import java.util.List;

/**
 * Business logic: add, find, update, delete, statistics.
 * Never prints menus or reads input - that is Main's job.
 */
public class StudentManager {
    private final List<Student> students;

    public StudentManager(List<Student> initial) {
        this.students = new ArrayList<>(initial);
    }

    public List<Student> getAll() {
        return students;
    }

    /** Returns false if a student with this ID already exists. */
    public boolean addStudent(Student s) {
        if (findById(s.getId()) != null) return false;
        students.add(s);
        return true;
    }

    public Student findById(int id) {
        for (Student s : students) {
            if (s.getId() == id) return s;
        }
        return null;
    }

    /** Case-insensitive partial match on name. */
    public List<Student> searchByName(String keyword) {
        List<Student> result = new ArrayList<>();
        String key = keyword.toLowerCase();
        for (Student s : students) {
            if (s.getName().toLowerCase().contains(key)) result.add(s);
        }
        return result;
    }

    public boolean updateStudent(int id, String name, String course, double marks) {
        Student s = findById(id);
        if (s == null) return false;
        s.setName(name);
        s.setCourse(course);
        s.setMarks(marks);
        return true;
    }

    public boolean deleteStudent(int id) {
        Student s = findById(id);
        if (s == null) return false;
        return students.remove(s);
    }

    /** Returns ALL students sharing the highest marks (handles ties). */
    public List<Student> getToppers() {
        List<Student> toppers = new ArrayList<>();
        if (students.isEmpty()) return toppers;
        double max = students.get(0).getMarks();
        for (Student s : students) max = Math.max(max, s.getMarks());
        for (Student s : students) {
            if (s.getMarks() == max) toppers.add(s);
        }
        return toppers;
    }

    public double getAverage() {
        if (students.isEmpty()) return 0;
        double total = 0;
        for (Student s : students) total += s.getMarks();
        return total / students.size();
    }
}