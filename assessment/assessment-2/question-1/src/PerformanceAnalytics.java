import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Comparator;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.concurrent.CompletableFuture;

public class PerformanceAnalytics {

    // Predicate for filtering students above 75%
    private static final Predicate<Student> HIGH_PERFORMER =
            student -> student.getPercentage() > 75.0;


    // 1. Display all student details
    public void displayAllStudents(List<Student> students) {

        System.out.printf(
            "%-6s %-15s %-10s %-5s %7s %7s %7s %8s %9s%n",
            "ID", "Name", "Department", "Sem",
            "Sub1", "Sub2", "Sub3", "Total", "Percent"
        );

        System.out.println("-".repeat(90));

        students.forEach(System.out::println);

        System.out.println("-".repeat(90));
        System.out.println("Total Students: " + students.size());
    }


    // 2. Filter students scoring more than 75%
    public List<Student> filterHighPerformers(
            List<Student> students) {

        return students.stream()
                .filter(HIGH_PERFORMER)
                .toList();
    }


    // 3. Calculate overall average marks
    public double calculateAverage(List<Student> students) {

        return students.stream()
                .mapToDouble(Student::getAverageMarks)
                .average()
                .orElse(0.0);
    }


    // 4. Find the student with highest total marks
    public Optional<Student> findTopper(List<Student> students) {

        return students.stream()
                .max(Comparator.comparingDouble(
                        Student::getTotalMarks));
    }


    // 5. Group students by department
    public Map<String, List<Student>> groupByDepartment(
            List<Student> students) {

        return students.stream()
                .collect(Collectors.groupingBy(
                        Student::getDepartment,
                        TreeMap::new,
                        Collectors.toList()
                ));
    }


    // 6. Sort students by total marks
    public List<Student> sortByTotalMarks(
            List<Student> students) {

        return students.stream()
                .sorted(
                    Comparator.comparingDouble(
                        Student::getTotalMarks
                    ).reversed()
                    .thenComparingInt(Student::getStudentId)
                )
                .toList();
    }


    // 7. Search student by ID using Optional
    public Optional<Student> findStudentById(
            List<Student> students, int studentId) {

        return students.stream()
                .filter(student ->
                        student.getStudentId() == studentId)
                .findFirst();
    }


    // 8. Generate department-wise performance report
    public String generateDepartmentReport(
            List<Student> students) {

        Map<String, List<Student>> groupedStudents =
                groupByDepartment(students);

        StringBuilder report = new StringBuilder();

        report.append("\nDEPARTMENT-WISE PERFORMANCE REPORT\n");
        report.append("=".repeat(85)).append("\n");

        report.append(String.format(
            "%-12s %-10s %-12s %-12s %-15s %-12s%n",
            "Department", "Students", "Average",
            "Above 75%", "Topper", "Top Total"
        ));

        report.append("-".repeat(85)).append("\n");

        groupedStudents.forEach((department, members) -> {

            double average = calculateAverage(members);

            long highPerformers = members.stream()
                    .filter(HIGH_PERFORMER)
                    .count();

            Optional<Student> topper = findTopper(members);

            String topperName = topper
                    .map(Student::getStudentName)
                    .orElse("N/A");

            double topTotal = topper
                    .map(Student::getTotalMarks)
                    .orElse(0.0);

            report.append(String.format(
                "%-12s %-10d %-12.2f %-12d %-15s %-12.2f%n",
                department,
                members.size(),
                average,
                highPerformers,
                topperName,
                topTotal
            ));
        });

        report.append("=".repeat(85)).append("\n");

        return report.toString();
    }


    // 9. Generate complete performance report
    public String generatePerformanceReport(
            List<Student> students) {

        StringBuilder report = new StringBuilder();

        report.append("\nSTUDENT PERFORMANCE SUMMARY\n");
        report.append("=".repeat(60)).append("\n");

        report.append("Total Students: ")
                .append(students.size()).append("\n");

        report.append(String.format(
                "Overall Average Marks: %.2f%n",
                calculateAverage(students)));

        report.append("Students Above 75%: ")
                .append(filterHighPerformers(students).size())
                .append("\n");

        report.append("Overall Topper: ");

        findTopper(students).ifPresentOrElse(
            student -> report.append(student.getStudentName())
                    .append(" - ")
                    .append(student.getTotalMarks())
                    .append("/300\n"),

            () -> report.append("No student records available\n")
        );

        report.append("\nTOP 3 STUDENTS\n");
        report.append("-".repeat(60)).append("\n");

        sortByTotalMarks(students).stream()
                .limit(3)
                .forEach(student -> report.append(
                        String.format(
                            "%s - %.2f/300 (%.2f%%)%n",
                            student.getStudentName(),
                            student.getTotalMarks(),
                            student.getPercentage()
                        )
                ));

        report.append(generateDepartmentReport(students));

        return report.toString();
    }


    // 10. Asynchronous performance report
    public CompletableFuture<String> generateReportAsync(
            List<Student> students) {

        // Create an immutable snapshot of student records
        List<Student> snapshot = List.copyOf(students);

        return CompletableFuture.supplyAsync(() -> {

            String threadName =
                    Thread.currentThread().getName();

            return "Report generated by thread: "
                    + threadName + "\n"
                    + generatePerformanceReport(snapshot);
        });
    }
}