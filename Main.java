import java.io.*;
import java.util.*;

class Student {
    private String id;
    private String name;
    private int age;

    public Student() {}

    public Student(String id, String name, int age) {
        this.id = id.trim();
        this.name = name.trim();
        this.age = age;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id.trim(); }

    public String getName() { return name; }
    public void setName(String name) { this.name = name.trim(); }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    @Override
    public String toString() {
        return String.format("ID: %s | Name: %s | Age: %d", id, name, age);
    }

    public String toCSV() {
        return String.format("%s,%s,%d", escapeCSV(id), escapeCSV(name), age);
    }

    public static Student fromCSV(String csvLine) {
        String[] parts = csvLine.split(",", -1);
        if (parts.length < 3) return null;
        String id = unescapeCSV(parts[0]);
        String name = unescapeCSV(parts[1]);
        int age = 0;
        try { age = Integer.parseInt(parts[2].trim()); } catch (NumberFormatException e) {}
        return new Student(id, name, age);
    }

    private static String escapeCSV(String s) {
        if (s == null) return "";
        return s.replace("\n", " ").replace("\r", " ").replace(",", ";");
    }

    private static String unescapeCSV(String s) {
        if (s == null) return "";
        return s.replace(";", ",");
    }
}

class StudentManager {
    private List<Student> students = new ArrayList<>();
    private final String storageFile;

    public StudentManager(String storageFile) {
        this.storageFile = storageFile;
        loadFromFile();
    }

    public List<Student> getAll() { return students; }

    public boolean addStudent(Student s) {
        if (s == null || s.getId().isEmpty()) return false;
        if (findById(s.getId()).isPresent()) return false;
        students.add(s);
        return true;
    }

    public boolean removeById(String id) {
        Optional<Student> opt = findById(id);
        if (opt.isPresent()) {
            students.remove(opt.get());
            return true;
        }
        return false;
    }

    public Optional<Student> findById(String id) {
        return students.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public List<Student> searchByName(String term) {
        String t = term.toLowerCase();
        List<Student> res = new ArrayList<>();
        for (Student s : students) {
            if (s.getName().toLowerCase().contains(t)) res.add(s);
        }
        return res;
    }

    public void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(storageFile))) {
            for (Student s : students) {
                bw.write(s.toCSV());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error while saving file: " + e.getMessage());
        }
    }

    public void loadFromFile() {
        students.clear();
        File f = new File(storageFile);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                Student s = Student.fromCSV(line);
                if (s != null && !s.getId().isEmpty()) students.add(s);
            }
        } catch (IOException e) {
            System.out.println("Error while reading file: " + e.getMessage());
        }
    }
}

public class Main {
    private static final String STORAGE = "students.csv";

    public static void main(String[] args) {
        StudentManager mgr = new StudentManager(STORAGE);
        Scanner sc = new Scanner(System.in, "UTF-8");
        boolean running = true;

        System.out.println("==== Student Manager - OOP Project ====");

        while (running) {
            printMenu();
            System.out.print("Choose option: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    addStudentFlow(sc, mgr);
                    break;
                case "2":
                    listStudents(mgr);
                    break;
                case "3":
                    findStudentFlow(sc, mgr);
                    break;
                case "4":
                    removeStudentFlow(sc, mgr);
                    break;
                case "5":
                    searchByNameFlow(sc, mgr);
                    break;
                case "6":
                    mgr.saveToFile();
                    System.out.println("Data saved successfully.");
                    break;
                case "0":
                    System.out.println("Exiting... auto saving.");
                    mgr.saveToFile();
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option, try again.");
            }
            System.out.println();
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("1) Add Student");
        System.out.println("2) Show All Students");
        System.out.println("3) Find by ID");
        System.out.println("4) Remove by ID");
        System.out.println("5) Search by Name");
        System.out.println("6) Save Data");
        System.out.println("0) Exit");
    }

    private static void addStudentFlow(Scanner sc, StudentManager mgr) {
        System.out.print("Enter ID: ");
        String id = sc.nextLine().trim();
        System.out.print("Enter Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Enter Age: ");
        int age = 0;
        try {
            age = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid age, set to 0.");
        }
        Student s = new Student(id, name, age);
        boolean ok = mgr.addStudent(s);
        if (ok) System.out.println("Student added.");
        else System.out.println("Failed to add student (maybe duplicate ID).");
    }

    private static void listStudents(StudentManager mgr) {
        List<Student> list = mgr.getAll();
        if (list.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        System.out.println("Student List:");
        for (Student s : list) {
            System.out.println(" - " + s);
        }
    }

    private static void findStudentFlow(Scanner sc, StudentManager mgr) {
        System.out.print("Enter ID to search: ");
        String id = sc.nextLine().trim();
        Optional<Student> opt = mgr.findById(id);
        if (opt.isPresent()) System.out.println("Found: " + opt.get());
        else System.out.println("No student with this ID.");
    }

    private static void removeStudentFlow(Scanner sc, StudentManager mgr) {
        System.out.print("Enter ID to remove: ");
        String id = sc.nextLine().trim();
        boolean ok = mgr.removeById(id);
        if (ok) System.out.println("Student removed.");
        else System.out.println("No student removed, check ID.");
    }

    private static void searchByNameFlow(Scanner sc, StudentManager mgr) {
        System.out.print("Enter part of name: ");
        String term = sc.nextLine().trim();
        List<Student> res = mgr.searchByName(term);
        if (res.isEmpty()) {
            System.out.println("No results.");
            return;
        }
        System.out.println("Search results:");
        for (Student s : res) System.out.println(" - " + s);
    }
}