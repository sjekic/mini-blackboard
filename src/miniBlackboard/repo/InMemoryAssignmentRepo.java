package miniBlackboard.repo;

import miniBlackboard.model.Assignment;
import java.util.*;

public class InMemoryAssignmentRepo implements AssignmentRepo {
    private final Map<String, Assignment> byId = new HashMap<>();

    @Override
    public Assignment findById(String id) { return byId.get(id); }

    @Override
    public List<Assignment> findByCourse(String courseId) {
        List<Assignment> out = new ArrayList<>();
        for (Assignment a : byId.values()) if (a.getCourseId().equals(courseId)) out.add(a);
        return out;
    }

    @Override
    public List<Assignment> findAll() { return new ArrayList<>(byId.values()); }

    @Override
    public void save(Assignment a) { byId.put(a.getId(), a); }

    @Override
    public boolean deleteById(String id) { return byId.remove(id) != null; }
}
