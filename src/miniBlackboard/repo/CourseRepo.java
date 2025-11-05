package miniBlackboard.repo;

import miniBlackboard.model.Course;
import java.util.List;

public interface CourseRepo {
    Course findById(String id);
    Course findByCode(String code);
    List<Course> findAll();
    void save(Course course);
    boolean deleteById(String id);
}
