package miniBlackboard.service;

import miniBlackboard.model.Course;
import miniBlackboard.persist.Counters;
import miniBlackboard.util.Ids;

public class CourseFactory {
    private final Counters counters;
    public CourseFactory(Counters counters){
        this.counters = counters;
    }
    public Course newCourse(String code, String title, String description, String teacherId, int maxStudents){
        String id = Ids.fmt('C', counters.next('C'));
        return new Course(id, code, title, description, teacherId, maxStudents);
    }
}
