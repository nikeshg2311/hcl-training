import java.util.List;

public class StreamValidation {

    public static void main(String[] args) {

        List<Student> students =
            StudentDataset.getStudents();

        System.out.println("DAY 23 - AI STREAM VALIDATION");
        System.out.println("-----------------------------");

        System.out.println("\nPIPELINE 1 - ELIGIBLE STUDENTS");

        // AI-generated stream pipeline
        List<Student> eligibleStudents = students.stream()
                .filter(student -> student.marks() >= 50)
                .toList();

        eligibleStudents.forEach(student ->
                System.out.println(
                    student.name() + " - " + student.marks()
                )
        );

        System.out.println("Total eligible students: "
                + eligibleStudents.size());

        // Manual validation
        List<Integer> expectedIds = List.of(
            101, 102, 104, 105, 106, 108, 109, 110
        );

        List<Integer> actualIds = eligibleStudents.stream()
                .map(Student::id)
                .toList();

        boolean countValid = eligibleStudents.size() == 8;

        boolean recordsValid = actualIds.equals(expectedIds);

        boolean originalListValid =
                students.equals(StudentDataset.getStudents());

        System.out.println("\n--- VALIDATION RESULTS ---");

        System.out.println("Expected count: 8");
        System.out.println("Actual count: "
                + eligibleStudents.size());

        System.out.println("Expected IDs: " + expectedIds);
        System.out.println("Actual IDs: " + actualIds);

        System.out.println("Count validation: "
                + (countValid ? "PASS" : "FAIL"));

        System.out.println("Record validation: "
                + (recordsValid ? "PASS" : "FAIL"));

        System.out.println("Original list validation: "
                + (originalListValid ? "PASS" : "FAIL"));

        System.out.println("Final result: "
                + (countValid && recordsValid && originalListValid
                    ? "PASS" : "FAIL"));
    }
}