package miniBlackboard.service;

import miniBlackboard.model.Course;
import miniBlackboard.model.Enrollment;
import miniBlackboard.repo.CourseRepo;
import miniBlackboard.repo.EnrollmentRepo;

import java.util.List;
import java.util.Objects;

public class EnrollmentService {
    private final CourseRepo courses;
    private final EnrollmentRepo enrollments;
    public EnrollmentService(CourseRepo courses, EnrollmentRepo enrollments){
        this.courses = courses;
        this.enrollments = enrollments;
    }
    public List<Enrollment> myEnrollments(String studentId){
        return enrollments.findByStudent(studentId);
    }
    public void enroll(String courseId, String studentId){
        Course c = requireCourse(courseId);
        ensureCapacity(c);
        if(enrollments.find(courseId, studentId)!=null)
            throw new IllegalStateException("Already enrolled");
        enrollments.save(new Enrollment(courseId, studentId, null));
        }
    public boolean unenroll(String courseId, String studentId) {
        return enrollments.delete(courseId, studentId);
    }
    public List<Enrollment> roster(String courseId){
        return enrollments.findByCourse(courseId);
    }
    public void setGrade(String courseId, String studentId, String grade){
        Enrollment e = enrollments.find(courseId, studentId);
        if(e==null) throw new IllegalArgumentException("Not enrolled");
        e.setGrade(grade);
        enrollments.save(e);
    }
    private Course requireCourse(String courseId){
        Objects.requireNonNull(courseId);
        Course c = courses.findById(courseId);
        if (c==null) throw new IllegalArgumentException("No course with id: "+courseId);
        return c;
    }
    private void ensureCapacity(Course c){
        int enrolled = enrollments.findByCourse(c.getId()).size();
        if(enrolled>=c.getMaxStudents())
            throw new IllegalStateException("Course is full");
    }
}
