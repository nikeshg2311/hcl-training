public final class Student {

    private final int studentId;
    private final String studentName;
    private final String department;
    private final int semester;
    private final double subject1;
    private final double subject2;
    private final double subject3;

    // Constructor
    public Student(int studentId, String studentName,
                   String department, int semester,
                   double subject1, double subject2,
                   double subject3) {

        if (studentId <= 0) {
            throw new IllegalArgumentException(
                    "Student ID must be positive.");
        }

        if (studentName == null || studentName.isBlank()) {
            throw new IllegalArgumentException(
                    "Student name cannot be empty.");
        }

        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException(
                    "Department cannot be empty.");
        }

        if (semester < 1 || semester > 8) {
            throw new IllegalArgumentException(
                    "Semester must be between 1 and 8.");
        }

        validateMarks(subject1);
        validateMarks(subject2);
        validateMarks(subject3);

        this.studentId = studentId;
        this.studentName = studentName.strip();
        this.department = department.strip().toUpperCase(
                java.util.Locale.ROOT);
        this.semester = semester;
        this.subject1 = subject1;
        this.subject2 = subject2;
        this.subject3 = subject3;
    }

    // Marks validation
    private static void validateMarks(double marks) {
        if (!Double.isFinite(marks) || marks < 0 || marks > 100) {
            throw new IllegalArgumentException(
                    "Marks must be between 0 and 100.");
        }
    }

    // Getter methods
    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getDepartment() {
        return department;
    }

    public int getSemester() {
        return semester;
    }

    public double getSubject1() {
        return subject1;
    }

    public double getSubject2() {
        return subject2;
    }

    public double getSubject3() {
        return subject3;
    }

    // Calculate total marks
    public double getTotalMarks() {
        return subject1 + subject2 + subject3;
    }

    // Calculate average marks
    public double getAverageMarks() {
        return getTotalMarks() / 3.0;
    }

    // Calculate percentage
    public double getPercentage() {
        return (getTotalMarks() / 300.0) * 100;
    }

    // Display student details
    @Override
    public String toString() {
        return String.format(
            "%-6d %-15s %-10s %-5d %7.2f %7.2f %7.2f %8.2f %8.2f%%",
            studentId, studentName, department, semester,
            subject1, subject2, subject3,
            getTotalMarks(), getPercentage()
        );
    }
}