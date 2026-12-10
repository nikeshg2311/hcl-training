import java.util.List;

public class StudentDataset {

    public static List<Student> getStudents() {

        return List.of(
            new Student(101, "Arun", "IT", 85),
            new Student(102, "Priya", "CSE", 92),
            new Student(103, "Kumar", "IT", 45),
            new Student(104, "Divya", "CSE", 78),
            new Student(105, "Ajay", "ECE", 50),
            new Student(106, "Kavya", "IT", 65),
            new Student(107, "Rahul", "ECE", 35),
            new Student(108, "Sneha", "CSE", 88),
            new Student(109, "Manoj", "ECE", 72),
            new Student(110, "Anitha", "IT", 50)
        );
    }
}