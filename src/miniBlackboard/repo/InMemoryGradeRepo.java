package miniBlackboard.repo;

import miniBlackboard.model.GradeEntry;
import java.util.*;

import java.util.List;

public class InMemoryGradeRepo implements GradeRepo{
    private final Map<String, GradeEntry> byPair = new HashMap<>();
    private final Map<String, String> assignmentToCourse = new HashMap<>();
    private static String k(String a, String s){ return a+"|"+s;}
    @Override
    public void save(GradeEntry g) {
        byPair.put(k(g.getAssignmentId(), g.getStudentId()), g);
    }

    @Override
    public boolean delete(String assignmentId, String studentId) {
        return byPair.remove(k(assignmentId, studentId)) != null;
    }

    @Override
    public GradeEntry find(String assignmentId, String studentId) {
        return byPair.get(k(assignmentId, studentId));
    }

    @Override
    public List<GradeEntry> findByAssignment(String assignmentId) {
        List<GradeEntry> out = new ArrayList<>();
        for (GradeEntry g : byPair.values()) if (g.getAssignmentId().equals(assignmentId)) out.add(g);
        return out;
    }

    @Override
    public List<GradeEntry> findByStudentInCourse(String studentId, String courseId) {
        List<GradeEntry> out = new ArrayList<>();
        for(GradeEntry g : byPair.values()){
            String aId = g.getAssignmentId();
            String cId = assignmentToCourse.get(aId);
            if (cId != null && cId.equals(courseId) && g.getStudentId().equals(studentId)) out.add(g);
        }
        return out;
    }

    @Override
    public List<GradeEntry> findAll() {
        return new ArrayList<>(byPair.values());
    }
    public void setAssignmentCourse(String assignmentId, String courseId){
        assignmentToCourse.put(assignmentId, courseId);
    }
}
