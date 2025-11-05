package miniBlackboard.service;

import miniBlackboard.model.Course;
import miniBlackboard.model.User;
import miniBlackboard.model.Teacher;
import miniBlackboard.repo.CourseRepo;
import miniBlackboard.repo.UserRepo;
import miniBlackboard.repo.EnrollmentRepo;

import java.util.List;
import java.util.Objects;

public class CourseService {
    private final CourseRepo courses;
    private final EnrollmentRepo enrollments;
    private final CourseFactory factory;
    private final UserRepo users;

    public CourseService(CourseRepo courses, EnrollmentRepo enrollments, CourseFactory factory, UserRepo users){
        this.courses = courses;
        this.enrollments = enrollments;
        this.factory = factory;
        this.users = users;
    }
    public Course createCourse(String code, String title, String description, String teacherId, int maxStudents){
        Course c = factory.newCourse(code, title, description, teacherId, maxStudents);
        courses.save(c);
        return c;
    }
    public void updateCourse(String courseId, String newCode, String newTitle, String newDescription, Integer newMaxStudents){
        Course c = requireCourse(courseId);
        if (newCode != null) c.setCode(newCode);
        if (newTitle != null) c.setTitle(newTitle);
        if (newDescription != null) c.setDescription(newDescription);
        if (newMaxStudents != null) c.setMaxStudents(newMaxStudents);
        courses.save(c);
    }
    public void assignTeacher(String courseId, String teacherId){
        Course c = requireCourse(courseId);
        if (teacherId == null || teacherId.isBlank()){
            c.setTeacherId(teacherId);
            courses.save(c);
            return;
        }
        User u = users.findById(teacherId.trim());
        if (!(u instanceof Teacher)){
            throw new IllegalArgumentException("Not a teacher: " + teacherId);
        }
        c.setTeacherId(u.getId());
        courses.save(c);
    }
    public boolean deleteCourse(String courseId){
        return courses.deleteById(courseId);
    }
    public Course findById(String courseId){ return courses.findById(courseId);}
    public Course findByCode(String code){ return courses.findByCode(code);}
    public List<Course> listAll() {return courses.findAll();}

    private Course requireCourse(String id){
        Objects.requireNonNull(id);
        Course c = courses.findById(id);
        if (c==null) throw new IllegalStateException("No course with id "+id);
        return c;
    }
}
