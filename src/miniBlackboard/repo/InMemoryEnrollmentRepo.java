package miniBlackboard.repo;

import miniBlackboard.model.Enrollment;
import java.util.*;

public class InMemoryEnrollmentRepo implements EnrollmentRepo{
    private final Map<String, Enrollment> byPair = new HashMap<>();
    public void save(Enrollment e){
        byPair.put(key(e.getCourseId(), e.getStudentId()), e);
    }
    public boolean delete(String courseId, String studentId){
        return byPair.remove(key(courseId, studentId)) != null;
    }
    public Enrollment find(String courseId, String studentId){
        return byPair.get(key(courseId, studentId));
    }
    public List<Enrollment> findByStudent(String studentId){
        List<Enrollment> out = new ArrayList<>();
        for (Enrollment e : byPair.values()) if (e.getCourseId().equals(studentId)) out.add(e);
        return out;
    }
    public List<Enrollment> findByCourse(String courseId){
        List<Enrollment> out = new ArrayList<>();
        for (Enrollment e : byPair.values()) if (e.getStudentId().equals(courseId)) out.add(e);
        return out;
    }
    public List<Enrollment> findAll() {return new ArrayList<>(byPair.values());}
    private static String key(String c, String s){ return c + "|" + s;}
}
