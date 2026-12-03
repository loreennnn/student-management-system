import java.io.*;
import java.util.*;

/**
 * Student Management System
 * Features: Add, View, Search, Update, Delete, Sort by marks, Persistent storage (CSV)
 */
public class StudentManagementSystem {

    // ---------- Model ----------
    static class Student {
        private final int roll;
        private String name;
        private String course;
        private double marks;

        Student(int roll, String name, String course, double marks) {
            this.roll = roll;
            this.name = name;
            this.course = course;
            this.marks = marks;
        }

        int getRoll() { return roll; }
        String getName() { return name; }
        String getCourse() { return course; }
        double getMarks() { return marks; }

        void setName(String name) { this.name = name; }
        void setCourse(String course) { this.course = course; }
        void setMarks(double marks) { this.marks = marks; }

        String grade() {
            if (marks >= 90) return "A+";
            if (marks >= 80) return "A";
            if (marks >= 70) return "B";
            if (marks >= 60) return "C";
            if (marks >= 40) return "D";
            return "F";
        }

        String toCsv() {
            return roll + "," + name.replace(",", " ") + "," + course.replace(",", " ") + "," + marks;
        }

        static Student fromCsv(String line) {
            String[] p = line.split(",");
            return new Student(Integer.parseInt(p[0]), p[1], p[2], Double.parseDouble(p[3]));
        }

        @Override
        public String toString() {
            return String.format("%-6d %-20s %-15s %-8.2f %-5s", roll, name, course, marks, grade());
        }
    }

    // ---------- Storage + Logic ----------
    static class StudentManager {
        private static final String FILE_NAME = "students.csv";
        private final Map<Integer, Student> students = new LinkedHashMap<>();

        StudentManager() { load(); }

        boolean add(Student s) {
            if (students.containsKey(s.getRoll())) return false;
            students.put(s.getRoll(), s);
            save();
            return true;
        }

        Student find(int roll) { return students.get(roll); }

        boolean delete(int roll) {
            boolean removed = students.remove(roll) != null;
            if (removed) save();
            return removed;
        }

        List<Student> all() { return new ArrayList<>(students.values()); }

        List<Student> sortedByMarks() {
            List<Student> list = all();
            list.sort((a, b) -> Double.compare(b.getMarks(), a.getMarks()));
            return list;
        }

        List<Student> searchByName(String keyword) {
            List<Student> result = new ArrayList<>();
            for (Student s : students.values()) {
                if (s.getName().toLowerCase().contains(keyword.toLowerCase())) result.add(s);
            }
            return result;
        }

        void save() {
            try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
                for (Student s : students.values()) pw.println(s.toCsv());
            } catch (IOException e) {
                System.out.println("Error saving data: " + e.getMessage());
            }
        }

        private void load() {
            File f = new File(FILE_NAME);
            if (!f.exists()) return;
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    Student s = Student.fromCsv(line);
                    students.put(s.getRoll(), s);
                }
            } catch (IOException | RuntimeException e) {
                System.out.println("Error loading data: " + e.getMessage());
            }
        }
    }

    // ---------- UI ----------
    private static final Scanner sc = new Scanner(System.in);
    private static final StudentManager manager = new StudentManager();

    public static void main(String[] args) {
        while (true) {
            printMenu();
            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewAll(manager.all());
                case 3 -> searchStudent();
                case 4 -> updateStudent();
                case 5 -> deleteStudent();
                case 6 -> { System.out.println("\n--- Ranked by Marks ---"); viewAll(manager.sortedByMarks()); }
                case 0 -> { System.out.println("Goodbye!"); return; }
                default -> System.out.println("Invalid choice, try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n===== STUDENT MANAGEMENT SYSTEM =====");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student (by roll / name)");
        System.out.println("4. Update Student");
        System.out.println("5. Delete Student");
        System.out.println("6. Rank by Marks");
        System.out.println("0. Exit");
    }

    private static void addStudent() {
        int roll = readInt("Roll no: ");
        if (manager.find(roll) != null) {
            System.out.println("Roll number already exists!");
            return;
        }
        String name = readString("Name: ");
        String course = readString("Course: ");
        double marks = readMarks();
        manager.add(new Student(roll, name, course, marks));
        System.out.println("Student added successfully.");
    }

    private static void viewAll(List<Student> list) {
        if (list.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        System.out.printf("%-6s %-20s %-15s %-8s %-5s%n", "Roll", "Name", "Course", "Marks", "Grade");
        System.out.println("-".repeat(58));
        list.forEach(System.out::println);
    }

    private static void searchStudent() {
        System.out.println("1. By roll number\n2. By name");
        int opt = readInt("Choose: ");
        if (opt == 1) {
            Student s = manager.find(readInt("Roll no: "));
            viewAll(s == null ? List.of() : List.of(s));
        } else if (opt == 2) {
            viewAll(manager.searchByName(readString("Name keyword: ")));
        } else {
            System.out.println("Invalid option.");
        }
    }

    private static void updateStudent() {
        Student s = manager.find(readInt("Roll no to update: "));
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        System.out.println("Leave blank to keep the current value.");
        System.out.print("New name (" + s.getName() + "): ");
        String name = sc.nextLine().trim();
        if (!name.isEmpty()) s.setName(name);

        System.out.print("New course (" + s.getCourse() + "): ");
        String course = sc.nextLine().trim();
        if (!course.isEmpty()) s.setCourse(course);

        System.out.print("New marks (" + s.getMarks() + "): ");
        String m = sc.nextLine().trim();
        if (!m.isEmpty()) {
            try {
                double marks = Double.parseDouble(m);
                if (marks >= 0 && marks <= 100) s.setMarks(marks);
                else System.out.println("Marks must be 0-100, keeping old value.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number, keeping old marks.");
            }
        }
        manager.save();
        System.out.println("Student updated.");
    }

    private static void deleteStudent() {
        int roll = readInt("Roll no to delete: ");
        System.out.println(manager.delete(roll) ? "Student deleted." : "Student not found.");
    }

    // ---------- Input helpers ----------
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("This field cannot be empty.");
        }
    }

    private static double readMarks() {
        while (true) {
            System.out.print("Marks (0-100): ");
            try {
                double m = Double.parseDouble(sc.nextLine().trim());
                if (m >= 0 && m <= 100) return m;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a valid number between 0 and 100.");
        }
    }
}
