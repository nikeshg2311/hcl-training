import java.util.List;

public final class StudentDataset {

    private StudentDataset() {
    }

    public static List<Student> getStudents() {

        return List.of(

            new Student(101, "Arun", "IT", 6, 85, 90, 80),

            new Student(102, "Priya", "CSE", 6, 95, 92, 98),

            new Student(103, "Kumar", "ECE", 4, 65, 70, 60),

            new Student(104, "Divya", "IT", 6, 78, 82, 80),

            new Student(105, "Ajay", "MECH", 4, 55, 60, 65),

            new Student(106, "Kavya", "CSE", 6, 88, 85, 91),

            new Student(107, "Rahul", "ECE", 4, 72, 75, 78),

            new Student(108, "Sneha", "IT", 6, 92, 94, 90),

            new Student(109, "Manoj", "MECH", 4, 68, 72, 70),

            new Student(110, "Anitha", "CSE", 6, 80, 85, 87)

        );
    }
}