package miniBlackboard.service;

import miniBlackboard.model.Assignment;
import miniBlackboard.model.Course;
import miniBlackboard.repo.AssignmentRepo;
import miniBlackboard.repo.CourseRepo;
import java.util.List;
import java.util.Objects;

public class AssignmentService {
    private final AssignmentRepo assignments;
    private final CourseRepo courses;
    private final AssignmentFactory factory;
    public AssignmentService(AssignmentRepo assignments, CourseRepo courses, AssignmentFactory factory){
        this.assignments = assignments;
        this.courses = courses;
        this.factory = factory;
    }
    public Assignment create(String courseId, String title, String desc, int maxPoints, String dueDate){
        Course c = requireCourse(courseId);
        Assignment a = factory.newAssignment(c.getId(), title, desc, maxPoints, dueDate);
        assignments.save(a);
        return a;
    }
    public void updateMeta(String assignmentId, String newTitle, String newDesc, Integer newMaxPoints, String newDueDate) {
        Assignment a = requireAssignment(assignmentId);
        if (newTitle != null) a.setTitle(newTitle);
        if (newDesc != null) a.setDescription(newDesc);
        if (newDueDate != null) a.setDueDate(newDueDate);
        assignments.save(a);
    }
    public boolean delete(String assignmentId){
        return assignments.deleteById(assignmentId);
    }
    public Assignment findById(String assignmentId) {
        return assignments.findById(assignmentId);
    }
    public List<Assignment> listByCourse(String courseId) { return assignments.findByCourse(courseId);}

    private Course requireCourse(String id){
        Objects.requireNonNull(id);
        Course c = courses.findById(id);
        if (c == null) throw new IllegalArgumentException("No course " + id);
        return c;
    }
    private Assignment requireAssignment(String id){
        Objects.requireNonNull(id);
        Assignment a = assignments.findById(id);
        if (a == null) throw new IllegalArgumentException("No assignment "+ id);
        return a;
    }
}
