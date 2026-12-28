package com.hcl.grades;

public enum Grade {
    FAIL, PASS, DISTINCTION;

    public static Grade fromMarks(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }
        if (marks < 50) {
            return FAIL;
        }
        return marks < 75 ? PASS : DISTINCTION;
    }
}
