package miniBlackboard.service;

import miniBlackboard.model.Assignment;
import miniBlackboard.persist.Counters;
import miniBlackboard.util.Ids;

public class AssignmentFactory {
    private final Counters counters;
    public AssignmentFactory(Counters counters) { this.counters = counters;}
    public Assignment newAssignment(String courseId, String title, String description, int maxPoints, String dueDate){
        String id = Ids.fmt('X', counters.next('X'));
        return new Assignment(id, courseId, title, description, maxPoints, dueDate);
    }
}
