import java.util.Comparator;
import java.util.List;

public class TopStudentsValidation {

    public static List<Student> getTopThree(
            List<Student> students) {

        // Original AI-generated pipeline
        List<Student> topThreeStudents = students.stream()
                .sorted(Comparator.comparingInt(Student::marks)
                        .reversed()
                        .thenComparingInt(Student::id))
                .limit(3)
                .toList();

        return topThreeStudents;
    }

    public static void main(String[] args) {

        List<Student> students =
                StudentDataset.getStudents();

        System.out.println("PIPELINE 3 - TOP STUDENTS");
        System.out.println("--------------------------");

        List<Student> topThreeStudents =
                getTopThree(students);

        topThreeStudents.forEach(student ->
                System.out.printf("%d, %s, %d%n",
                        student.id(),
                        student.name(),
                        student.marks()));

        // Test 1: Normal dataset

        List<Integer> expectedIds =
                List.of(102, 108, 101);

        List<Integer> actualIds =
                topThreeStudents.stream()
                        .map(Student::id)
                        .toList();

        boolean countValid =
                topThreeStudents.size() == 3;

        boolean rankingValid =
                actualIds.equals(expectedIds);

        boolean originalListValid =
                students.equals(StudentDataset.getStudents());

        System.out.println("\n--- TEST 1: NORMAL DATASET ---");

        System.out.println("Expected IDs: " + expectedIds);
        System.out.println("Actual IDs: " + actualIds);

        System.out.println("Count validation: "
                + (countValid ? "PASS" : "FAIL"));

        System.out.println("Ranking validation: "
                + (rankingValid ? "PASS" : "FAIL"));

        System.out.println("Original list validation: "
                + (originalListValid ? "PASS" : "FAIL"));

        // Test 2: Tie-breaking dataset

        List<Student> tieStudents = List.of(
                new Student(205, "Ravi", "IT", 95),
                new Student(204, "Meena", "CSE", 90),
                new Student(201, "Akash", "IT", 95),
                new Student(202, "Pooja", "ECE", 90),
                new Student(203, "Deepak", "CSE", 85)
        );

        List<Student> tieResult =
                getTopThree(tieStudents);

        List<Integer> expectedTieIds =
                List.of(201, 205, 202);

        List<Integer> actualTieIds =
                tieResult.stream()
                        .map(Student::id)
                        .toList();

        boolean tieValid =
                actualTieIds.equals(expectedTieIds);

        System.out.println("\n--- TEST 2: TIE-BREAKING ---");

        tieResult.forEach(student ->
                System.out.printf("%d, %s, %d%n",
                        student.id(),
                        student.name(),
                        student.marks()));

        System.out.println("Expected IDs: " + expectedTieIds);
        System.out.println("Actual IDs: " + actualTieIds);

        System.out.println("Tie-breaking validation: "
                + (tieValid ? "PASS" : "FAIL"));

        // Final validation

        boolean finalResult = countValid
                && rankingValid
                && originalListValid
                && tieValid;

        System.out.println("\n--- FINAL VALIDATION ---");

        System.out.println("Final result: "
                + (finalResult ? "PASS" : "FAIL"));
    }
}