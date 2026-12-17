/**
 * Model class: represents one student record.
 */
public class Student {
    private final int id;
    private String name;
    private String course;
    private double marks;

    public Student(int id, String name, String course, double marks) {
        this.id = id;
        this.name = name;
        this.course = course;
        this.marks = marks;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCourse() { return course; }
    public double getMarks() { return marks; }

    public void setName(String name) { this.name = name; }
    public void setCourse(String course) { this.course = course; }
    public void setMarks(double marks) { this.marks = marks; }

    /** Grade based on marks. */
    public String getGrade() {
        if (marks >= 90) return "A+";
        if (marks >= 75) return "A";
        if (marks >= 60) return "B";
        if (marks >= 40) return "C";
        return "F";
    }

    /** One line in students.txt: id,name,course,marks */
    public String toFileString() {
        return id + "," + name + "," + course + "," + marks;
    }

    /** Builds a Student from a file line. Returns null if the line is invalid. */
    public static Student fromFileString(String line) {
        try {
            String[] p = line.split(",");
            if (p.length != 4) return null;
            return new Student(Integer.parseInt(p[0].trim()), p[1].trim(),
                    p[2].trim(), Double.parseDouble(p[3].trim()));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return String.format("%-6d %-20s %-10s %7.2f   %s", id, name, course, marks, getGrade());
    }
}