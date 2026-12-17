import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Storage: saves and loads students from a text file.
 */
public class FileHandler {

    public static void save(List<Student> list, String path) {
        try (PrintWriter out = new PrintWriter(new FileWriter(path))) {
            for (Student s : list) {
                out.println(s.toFileString());
            }
        } catch (IOException e) {
            System.out.println("Error: could not save data (" + e.getMessage() + ")");
        }
    }

    /** Returns an empty list if the file doesn't exist yet. */
    public static List<Student> load(String path) {
        List<Student> list = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Student s = Student.fromFileString(line);
                if (s != null) list.add(s);
                else System.out.println("Skipped bad line in file: " + line);
            }
        } catch (IOException e) {
            System.out.println("Error: could not read data (" + e.getMessage() + ")");
        }
        return list;
    }
}