package miniBlackboard.service;

import miniBlackboard.model.Assignment;
import miniBlackboard.model.Enrollment;
import miniBlackboard.model.GradeEntry;
import miniBlackboard.repo.AssignmentRepo;
import miniBlackboard.repo.EnrollmentRepo;
import miniBlackboard.repo.GradeRepo;
import java.util.List;
import java.util.Objects;

import miniBlackboard.repo.GradeRepo;

public class GradingService {
    private final AssignmentRepo assignments;
    private final EnrollmentRepo enrollments;
    private final GradeRepo grades;

    public GradingService(AssignmentRepo assignments, EnrollmentRepo enrollments, GradeRepo grades){
        this.assignments = assignments;
        this.enrollments = enrollments;
        this.grades = grades;
    }
    public void setScore(String assignmentId, String studentId, Integer score){
        Assignment a = requireAssignment(assignmentId);
        ensureStudentEnrolled(a.getCourseId(), studentId);
        if (score != null && score > a.getMaxPoints())
            throw new IllegalArgumentException("Score cannot exceed maxPoints");
        GradeEntry g = grades.find(assignmentId, studentId);
        if (g==null) g = new GradeEntry(assignmentId, studentId, score);
        else g.setScore(score);
        grades.save(g);
        gradesSetAssignmentCourseIfSupported(assignmentId, a.getCourseId());
    }

    public List<GradeEntry> gradesForAssignment(String assignmentId) {
        return grades.findByAssignment(assignmentId);
    }
    public double finalPercentage(String courseId, String studentId){
        double sum = 0.0, denom=0.0;
        for (Assignment a: assignments.findByCourse(courseId)){
            GradeEntry g = grades.find(a.getId(), studentId);
            if (g!=null && g.getScore() != null){
                sum += g.getScore();
                denom += a.getMaxPoints();
            }
        }
        return denom == 0.0 ? 0.0 : (sum/denom) * 100.0;
    }
    private Assignment requireAssignment(String id){
        Objects.requireNonNull(id);
        Assignment a = assignments.findById(id);
        if (a == null) throw new IllegalArgumentException("No assignement "+id);
        return a;
    }
    private void ensureStudentEnrolled(String courseId, String studentId){
        boolean enrolled = false;
        for (Enrollment e: enrollments.findByCourse(courseId)) {
            if (e.getStudentId().equals(studentId)) {
                enrolled = true;
                break;
            }
        }
        if(!enrolled) throw new IllegalStateException("Student not enrolled in the course "+courseId);
        }
        private void gradesSetAssignmentCourseIfSupported(String assignmentId, String courseId){
        try {
            var m = grades.getClass().getMethod("setAssignmentCourse", String.class, String.class);
            m.invoke(grades, assignmentId, courseId);
        } catch(Exception ignore){}
    }
}
