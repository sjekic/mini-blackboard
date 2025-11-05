package miniBlackboard.repo;

import miniBlackboard.model.GradeEntry;
import java.util.List;

public interface GradeRepo {
    void save(GradeEntry g);
    boolean delete(String assignmentId, String studentId);
    GradeEntry find(String assignmentId, String studentId);
    List<GradeEntry> findByAssignment(String assignmentId);
    List<GradeEntry> findByStudentInCourse(String studentId, String courseId);
    List<GradeEntry> findAll();
}
