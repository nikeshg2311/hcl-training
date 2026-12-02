import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Function;
import java.util.function.Consumer;

public class StudentFilterApp {

    public static void main(String[] args) {

        // Create a collection of students
        List<Student> students = new ArrayList<>();

        // Add 10 students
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

        // Predicate: Filter students scoring 50 or above
        Predicate<Student> passedStudent =
                student -> student.getMarks() >= 50;

        // Function: Convert Student object into display string
        Function<Student, String> displayStudent =
                student -> "ID: " + student.getStudentId()
                        + " | Name: " + student.getName()
                        + " | Marks: " + student.getMarks();

        // Consumer: Print the display string
        Consumer<String> printStudent =
                result -> System.out.println(result);

        System.out.println("===== STUDENT FILTER APPLICATION =====");

        System.out.println("Total Students: " + students.size());

        System.out.println("\nStudents scoring 50 or above:");

        // Stream pipeline
        students.stream()
                .filter(passedStudent)
                .map(displayStudent)
                .forEach(printStudent);
    }
}