package miniBlackboard.repo;

import miniBlackboard.model.Assignment;
import java.util.List;

public interface AssignmentRepo {
    Assignment findById(String id);
    List<Assignment> findByCourse(String courseId);
    List<Assignment> findAll();
    void save(Assignment a);
    boolean deleteById(String id);
}
