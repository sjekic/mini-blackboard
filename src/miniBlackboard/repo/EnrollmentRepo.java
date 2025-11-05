package miniBlackboard.repo;

import miniBlackboard.model.Enrollment;
import java.util.List;

public interface EnrollmentRepo {
    void save(Enrollment e);
    boolean delete(String courseId, String studentId);
    Enrollment find(String courseId, String studentId);
    List<Enrollment> findByCourse(String courseId);
    List<Enrollment> findByStudent(String studentId);
    List<Enrollment> findAll();
}
