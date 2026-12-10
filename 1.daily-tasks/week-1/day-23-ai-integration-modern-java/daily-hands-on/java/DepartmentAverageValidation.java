import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DepartmentAverageValidation {

    public static void main(String[] args) {

        List<Student> students =
                StudentDataset.getStudents();

        System.out.println("PIPELINE 2 - DEPARTMENT AVERAGE");
        System.out.println("--------------------------------");

        // Original AI-generated pipeline
        Map<String, Double> averageMarksByDepartment =
                students.stream()
                .collect(Collectors.groupingBy(
                        Student::department,
                        Collectors.averagingInt(Student::marks)
                ));

        averageMarksByDepartment.forEach(
                (department, averageMarks) ->
                System.out.printf("%s: %.2f%n",
                        department, averageMarks));

        // Independently calculated expected results
        Map<String, Double> expectedAverages = Map.of(
                "IT", 61.25,
                "CSE", 86.0,
                "ECE", 157.0 / 3
        );

        System.out.println("\n--- VALIDATION RESULTS ---");

        boolean countValid =
                averageMarksByDepartment.size() == 3;

        boolean averagesValid = true;

        for (String department : expectedAverages.keySet()) {

            double expected = expectedAverages.get(department);

            Double actual =
                    averageMarksByDepartment.get(department);

            boolean valid = actual != null &&
                    Math.abs(expected - actual) < 0.000001;

            if (!valid) {
                averagesValid = false;
            }

            System.out.printf(
                    "%s | Expected: %.2f | Actual: %.2f | %s%n",
                    department,
                    expected,
                    actual,
                    valid ? "PASS" : "FAIL"
            );
        }

        boolean originalListValid =
                students.equals(StudentDataset.getStudents());

        System.out.println("\nExpected departments: 3");

        System.out.println("Actual departments: "
                + averageMarksByDepartment.size());

        System.out.println("Department count validation: "
                + (countValid ? "PASS" : "FAIL"));

        System.out.println("Average marks validation: "
                + (averagesValid ? "PASS" : "FAIL"));

        System.out.println("Original list validation: "
                + (originalListValid ? "PASS" : "FAIL"));

        System.out.println("Final result: "
                + (countValid && averagesValid && originalListValid
                    ? "PASS" : "FAIL"));
    }
}