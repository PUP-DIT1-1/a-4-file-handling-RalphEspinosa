import java.io.*;
import java.util.*;

public class StudentRecordSystem {
    static final String FILE_NAME = "students.txt";
    static final int MAX_STUDENTS = 100;

    static String[] names  = new String[MAX_STUDENTS];
    static int[]    ages   = new int[MAX_STUDENTS];
    static String[] grades = new String[MAX_STUDENTS];
    static int count = 0;

    static Scanner scanner = new Scanner(System.in);
    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            showMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": addStudent();    break;
                case "2": displayAll();    break;
                case "3": updateStudent(); break;
                case "4": deleteStudent(); break;
                case "5": searchStudent(); break;
                case "0": running = false; System.out.println("\nGoodbye!"); break;
                default:  System.out.println("[!] Invalid choice. Try again.");
            }
        }
    }
    static void showMenu() {
        System.out.println("==============================");
        System.out.println("|           MENU             |");
        System.out.println("==============================");
        System.out.println("|  1. Add Student            |");
        System.out.println("|  2. Display All Students   |");
        System.out.println("|  3. Update Student         |");
        System.out.println("|  4. Delete Student         |");
        System.out.println("|  5. Search Student         |");
        System.out.println("|  0. Exit                   |");
        System.out.println("==============================");
        System.out.print("Enter choice: ");
    }
    static void addStudent() {
        if (count >= MAX_STUDENTS) {
            System.out.println("[!] Storage full. Cannot add more students.");
            return;
        }

        System.out.println("\n==Add New Student==");

        String name  = promptNonEmpty("Enter Student Name : ");
        int    age   = promptAge("Enter Student Age  : ");
        String grade = promptNonEmpty("Enter Grade        : ");

        names[count]  = name;
        ages[count]   = age;
        grades[count] = grade;
        count++;

        saveToFile();
        System.out.println("Student added and saved.");
    }
    static void displayAll() {
        System.out.println("\n==Student Records==");
        if (count == 0) {
            System.out.println("  (No records found.)");
            return;
        }
        System.out.printf("%-5s %-20s %-8s %-8s%n", "No.", "Name", "Age", "Grade");
        System.out.println("=".repeat(40));
        for (int i = 0; i < count; i++) {
            System.out.printf("%-5d %-20s %-8d %-8s%n",
                (i + 1), names[i], ages[i], grades[i]);
        }
        System.out.println("=".repeat(40));
        System.out.println("  Total: " + count + " student(s).");
    }
    static void updateStudent() {
        System.out.println("\n==Update Student==");
        if (count == 0) { System.out.println("  (No records to update.)"); return; }

        displayAll();
        int idx = promptIndex("Enter record number to update: ") - 1;

        System.out.println("  Current → Name: " + names[idx] + " | Age: " + ages[idx] + " | Grade: " + grades[idx]);
        System.out.println("  (Press ENTER to keep current value)");

        System.out.print("  New Name  [" + names[idx] + "]: ");
        String newName = scanner.nextLine().trim();
        if (!newName.isEmpty()) names[idx] = newName;

        System.out.print("  New Age   [" + ages[idx] + "]: ");
        String newAgeStr = scanner.nextLine().trim();
        if (!newAgeStr.isEmpty()) {
            int parsed = parseAge(newAgeStr);
            if (parsed != -1) ages[idx] = parsed;
            else System.out.println("  [!] Invalid age entered. Age not changed.");
        }

        System.out.print("  New Grade [" + grades[idx] + "]: ");
        String newGrade = scanner.nextLine().trim();
        if (!newGrade.isEmpty()) grades[idx] = newGrade;

        saveToFile();
        System.out.println("[✓] Student updated and saved.");
    }
    static void deleteStudent() {
        System.out.println("\n==Delete Student==");
        if (count == 0) { System.out.println("  (No records to delete.)"); return; }

        displayAll();
        int idx = promptIndex("Enter record number to delete: ") - 1;

        System.out.println("  Found → " + names[idx] + ", Age: " + ages[idx]);
        System.out.print("  Confirm delete? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (confirm.equals("yes") || confirm.equals("y")) {
            for (int i = idx; i < count - 1; i++) {
                names[i]  = names[i + 1];
                ages[i]   = ages[i + 1];
                grades[i] = grades[i + 1];
            }
            names[count - 1]  = null;
            grades[count - 1] = null;
            ages[count - 1]   = 0;
            count--;

            saveToFile();
            System.out.println("[✓] Student deleted and file updated.");
        } else {
            System.out.println("  Delete cancelled.");
        }
    }
    static void searchStudent() {
        System.out.println("\n==Search Student==");
        String keyword = promptNonEmpty("Enter name or age to search: ").toLowerCase();

        boolean found = false;
        System.out.printf("%-5s %-20s %-8s %-8s%n", "No.", "Name", "Age", "Grade");
        System.out.println("=".repeat(40));
        for (int i = 0; i < count; i++) {
            if (names[i].toLowerCase().contains(keyword) ||
                String.valueOf(ages[i]).equals(keyword)) {
                System.out.printf("%-5d %-20s %-8d %-8s%n",
                    (i + 1), names[i], ages[i], grades[i]);
                found = true;
            }
        }
        if (!found) System.out.println("  No matching records found.");
    }
    static void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (int i = 0; i < count; i++) {
                writer.write(names[i] + "|" + ages[i] + "|" + grades[i]);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("[!] Error saving file: " + e.getMessage());
        }
    }
    static void loadFromFile() {
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            System.out.println("[i] No existing file found. Starting fresh.");
            try {
                file.createNewFile();
                System.out.println("[✓] New file '" + FILE_NAME + "' created.");
            } catch (IOException e) {
                System.out.println("[!] Could not create file: " + e.getMessage());
            }
            return;
        }

        System.out.println("[i] Loading records from '" + FILE_NAME + "'...");
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null && count < MAX_STUDENTS) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\|", 3);
                if (parts.length == 3) {
                    names[count]  = parts[0];
                    ages[count]   = parseAge(parts[1]) != -1 ? parseAge(parts[1]) : 0;
                    grades[count] = parts[2];
                    count++;
                }
            }
            System.out.println("[✓] " + count + " record(s) loaded.");
        } catch (IOException e) {
            System.out.println("[!] Error reading file: " + e.getMessage());
        }
    }
    static String promptNonEmpty(String prompt) {
        String input = "";
        while (input.isEmpty()) {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (input.isEmpty()) System.out.println("  [!] Input cannot be empty.");
        }
        return input;
    }
    static int promptAge(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            int age = parseAge(input);
            if (age != -1) return age;
            System.out.println("  [!] Please enter a valid age (1–80).");
        }
    }
    static int parseAge(String input) {
        try {
            int age = Integer.parseInt(input.trim());
            if (age >= 1 && age <= 80) return age;
        } catch (NumberFormatException ignored) {}
        return -1;
    }

    // Prompt for a valid record number within range
    static int promptIndex(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int idx = Integer.parseInt(input);
                if (idx >= 1 && idx <= count) return idx;
                System.out.println("  [!] Enter a number between 1 and " + count + ".");
            } catch (NumberFormatException e) {
                System.out.println("  [!] Invalid number.");
            }
        }
    }
}