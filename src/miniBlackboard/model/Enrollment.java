package miniBlackboard.model;

import java.util.Objects;

public class Enrollment {
    private final String courseId;
    private final String studentId;
    private String grade;
    public Enrollment(String courseId, String studentId, String grade){
        this.courseId = Objects.requireNonNull(courseId, "Course ID");
        this.studentId = Objects.requireNonNull(studentId, "Student ID");
        this.grade = (grade == null || grade.isBlank()) ? null : grade.trim();
    }
    public String getCourseId(){return courseId;}
    public String getStudentId(){return studentId;}
    public String getGrade(){return grade;}
    public void setGrade(String grade) {this.grade = (grade == null || grade.isBlank()) ? null : grade.trim();}
}
