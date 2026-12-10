import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

public class StudentPerformanceApp {

    private static final Scanner scanner = new Scanner(System.in);

    private static final PerformanceAnalytics analytics =
            new PerformanceAnalytics();

    private static final List<Student> students =
            new ArrayList<>(StudentDataset.getStudents());

    public static void main(String[] args) {

        System.out.println("Student Performance Analytics System");
        System.out.println("10 initial student records loaded.");

        while (true) {

            displayMenu();

            int choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1 -> {
                    System.out.println("\nALL STUDENT RECORDS");
                    analytics.displayAllStudents(students);
                }

                case 2 -> addStudent();

                case 3 -> {
                    System.out.println("\nSTUDENTS ABOVE 75%");

                    List<Student> filtered =
                            analytics.filterHighPerformers(students);

                    analytics.displayAllStudents(filtered);
                }

                case 4 -> {
                    System.out.printf(
                        "%nOverall Average Marks: %.2f%n",
                        analytics.calculateAverage(students)
                    );
                }

                case 5 -> {
                    System.out.println("\nHIGHEST SCORING STUDENT");

                    analytics.findTopper(students)
                            .ifPresentOrElse(
                                student -> analytics.displayAllStudents(
                                        List.of(student)),
                                () -> System.out.println(
                                        "No student records available.")
                            );
                }

                case 6 -> displayGroupedStudents();

                case 7 -> {
                    System.out.println("\nSTUDENT RANKINGS");

                    List<Student> rankedStudents =
                            analytics.sortByTotalMarks(students);

                    analytics.displayAllStudents(rankedStudents);
                }

                case 8 -> searchStudent();

                case 9 -> {
                    System.out.println(
                        analytics.generateDepartmentReport(students)
                    );
                }

                case 10 -> generateAsyncReport();

                case 0 -> {
                    System.out.println(
                        "\nThank you for using the application."
                    );

                    scanner.close();
                    return;
                }

                default -> System.out.println(
                        "Invalid choice. Please try again.");
            }
        }
    }


    // Display application menu
    private static void displayMenu() {

        System.out.println("\n" + "=".repeat(55));

        System.out.println(
                " STUDENT PERFORMANCE ANALYTICS AND MANAGEMENT");

        System.out.println("=".repeat(55));

        System.out.println("1. Display All Students");
        System.out.println("2. Add New Student");
        System.out.println("3. Filter Students Above 75%");
        System.out.println("4. Calculate Average Marks");
        System.out.println("5. Display Highest Scoring Student");
        System.out.println("6. Group Students by Department");
        System.out.println("7. Display Student Rankings");
        System.out.println("8. Search Student by ID");
        System.out.println("9. Department-wise Performance Report");
        System.out.println("10. Generate Asynchronous Performance Report");
        System.out.println("0. Exit");

        System.out.println("=".repeat(55));
    }


    // Add a new student
    private static void addStudent() {

        System.out.println("\nADD NEW STUDENT");

        int id = readInt("Enter Student ID: ");

        if (id <= 0) {
            System.out.println("Student ID must be positive.");
            return;
        }

        if (analytics.findStudentById(students, id).isPresent()) {
            System.out.println("Student ID already exists.");
            return;
        }

        System.out.print("Enter Student Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter Department: ");
        String department = scanner.nextLine();

        int semester = readInt("Enter Semester: ");

        double subject1 = readDouble("Enter Subject 1 Marks: ");
        double subject2 = readDouble("Enter Subject 2 Marks: ");
        double subject3 = readDouble("Enter Subject 3 Marks: ");

        try {

            Student student = new Student(
                id, name, department, semester,
                subject1, subject2, subject3
            );

            students.add(student);

            System.out.println("Student added successfully.");
            System.out.println("Total Students: " + students.size());

        } catch (IllegalArgumentException e) {

            System.out.println("Unable to add student: "
                    + e.getMessage());
        }
    }


    // Display department-wise grouped students
    private static void displayGroupedStudents() {

        System.out.println("\nDEPARTMENT-WISE STUDENT GROUPING");

        Map<String, List<Student>> groupedStudents =
                analytics.groupByDepartment(students);

        groupedStudents.forEach((department, members) -> {

            System.out.println("\nDepartment: " + department);

            analytics.displayAllStudents(members);
        });
    }


    // Search student using Optional
    private static void searchStudent() {

        System.out.println("\nSEARCH STUDENT");

        int id = readInt("Enter Student ID: ");

        analytics.findStudentById(students, id)
                .ifPresentOrElse(

                    student -> {
                        System.out.println("Student found.");

                        analytics.displayAllStudents(
                                List.of(student));
                    },

                    () -> System.out.println(
                            "Student not found with ID: " + id)
                );
    }


    // Generate report using CompletableFuture
    private static void generateAsyncReport() {

        System.out.println("\nASYNCHRONOUS PERFORMANCE REPORT");

        System.out.println("Main thread: "
                + Thread.currentThread().getName());

        CompletableFuture<String> future =
                analytics.generateReportAsync(students);

        System.out.println("Report generation requested.");
        System.out.println("Main thread continues processing...");
        System.out.println("Current student count: " + students.size());

        try {

            String report = future.join();

            System.out.println(report);
            System.out.println("Asynchronous report completed successfully.");

        } catch (CompletionException e) {

            System.out.println("Report generation failed: "
                    + e.getMessage());
        }
    }


    // Read integer input safely
    private static int readInt(String message) {

        while (true) {

            System.out.print(message);

            try {
                return Integer.parseInt(
                        scanner.nextLine().strip());

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input. Enter a valid integer.");
            }
        }
    }


    // Read decimal input safely
    private static double readDouble(String message) {

        while (true) {

            System.out.print(message);

            try {
                return Double.parseDouble(
                        scanner.nextLine().strip());

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input. Enter a valid number.");
            }
        }
    }
}