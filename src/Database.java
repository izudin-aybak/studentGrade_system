import java.io.*;
import java.util.*;

public class Database {

    private static final String USERS_FILE    = "users.dat";
    private static final String STUDENTS_FILE = "students.dat";

    // ── USERS ────────────────────────────────────────────────────

    public static List<User> loadUsers() {
        return loadList(USERS_FILE);
    }

    public static void saveUser(User user) {
        List<User> users = loadUsers();
        users.add(user);
        saveList(USERS_FILE, users);
    }

    public static boolean userExists(String username) {
        for (User u : loadUsers())
            if (u.getUsername().equalsIgnoreCase(username)) return true;
        return false;
    }

    public static User findUser(String username, String password) {
        for (User u : loadUsers())
            if (u.getUsername().equalsIgnoreCase(username)
                    && u.getPassword().equals(password)) return u;
        return null;
    }

    // ── STUDENTS ─────────────────────────────────────────────────

    public static List<Student> loadStudents() {
        return loadList(STUDENTS_FILE);
    }

    public static void saveStudent(Student student) {
        List<Student> students = loadStudents();
        students.add(student);
        saveList(STUDENTS_FILE, students);
    }

    public static List<Student> getStudentsForUser(String username) {
        List<Student> result = new ArrayList<>();
        for (Student s : loadStudents())
            if (s.getOwner().equalsIgnoreCase(username)) result.add(s);
        return result;
    }

    // ✅ Delete a student record
    public static void deleteStudent(Student target) {
        List<Student> all = loadStudents();
        all.removeIf(s -> s.getName().equals(target.getName())
                && s.getId().equals(target.getId())
                && s.getOwner().equals(target.getOwner()));
        saveList(STUDENTS_FILE, all);
    }

    // ── HELPERS ──────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private static <T> List<T> loadList(String filename) {
        File f = new File(filename);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            return (List<T>) in.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private static <T> void saveList(String filename, List<T> list) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filename))) {
            out.writeObject(list);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}