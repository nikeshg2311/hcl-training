import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.function.Function;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class StudentAnalyticsApp {

    // Switch expression to calculate grade
    public static String calculateGrade(int marks) {

        return switch (marks / 10) {
            case 10, 9 -> "A+";
            case 8 -> "A";
            case 7 -> "B";
            case 6 -> "C";
            case 5 -> "D";
            default -> "F";
        };
    }

    // Search student using Optional
    public static Optional<Student> findStudentById(
            List<Student> students, int id) {

        return students.stream()
                .filter(student -> student.getStudentId() == id)
                .findFirst();
    }

    // Display search result safely
    public static void searchStudent(
            List<Student> students, int id) {

        System.out.println("\nSearching for Student ID: " + id);

        Optional<Student> result =
                findStudentById(students, id);

        result.ifPresentOrElse(

                student -> System.out.println(
                        "Student found: " + student.getName()
                        + " | Marks: " + student.getMarks()
                        + " | Grade: "
                        + calculateGrade(student.getMarks())),

                () -> System.out.println(
                        "Student not found.")
        );
    }

    public static void main(String[] args) {

        List<Student> students = new ArrayList<>();

        students.add(new Student(101, "Arun", 85));
        students.add(new Student(102, "Bala", 45));
        students.add(new Student(103, "Charan", 72));
        students.add(new Student(104, "Deepak", 38));
        students.add(new Student(105, "Divya", 90));
        students.add(new Student(106, "Hari", 50));
        students.add(new Student(107, "Kavin", 65));
        students.add(new Student(108, "Meena", 49));
        students.add(new Student(109, "Priya", 78));
        students.add(new Student(110, "Rahul", 55));

        // Predicate to identify passed students
        Predicate<Student> passedStudent =
                student -> student.getMarks() >= 50;

        // Count passed students
        long passedCount = students.stream()
                .filter(passedStudent)
                .count();

        // Count failed students
        long failedCount = students.size() - passedCount;

        // Calculate highest mark
        int highestMark = students.stream()
                .mapToInt(Student::getMarks)
                .max()
                .orElse(0);

        // Calculate average mark
        double averageMark = students.stream()
                .mapToInt(Student::getMarks)
                .average()
                .orElse(0.0);

        // Function to format student details
        Function<Student, String> formatStudent =
                student -> String.format(
                        "%-5d %-12s %-8d %-6s",
                        student.getStudentId(),
                        student.getName(),
                        student.getMarks(),
                        calculateGrade(student.getMarks())
                );

        // Convert all student records into report rows
        String studentDetails = students.stream()
                .map(formatStudent)
                .collect(Collectors.joining("\n"));

        // Text block based report
        String report = """
                ==========================================
                       STUDENT PERFORMANCE REPORT
                ==========================================

                Total Students  : %d
                Passed Students : %d
                Failed Students : %d
                Highest Mark    : %d
                Average Mark    : %.2f

                ---------- STUDENT GRADE REPORT ----------

                %-5s %-12s %-8s %-6s
                ------------------------------------------
                %s
                ==========================================
                """;

        report = String.format(
                Locale.US,
                report,
                students.size(),
                passedCount,
                failedCount,
                highestMark,
                averageMark,
                "ID", "NAME", "MARKS", "GRADE",
                studentDetails
        );

        // Consumer to print the report
        Consumer<String> printReport = System.out::println;

        printReport.accept(report);

        // Optional search: existing student
        searchStudent(students, 105);

        // Optional search: nonexistent student
        searchStudent(students, 999);

        System.out.println("\n===== PROGRAM COMPLETED =====");
    }
}