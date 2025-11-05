package miniBlackboard.repo;

import miniBlackboard.model.Course;

import java.sql.Array;
import java.util.*;

public class InMemoryCourseRepo implements CourseRepo{
    private final Map<String, Course> byId = new HashMap<>();
    private final Map<String, String> codeToId = new HashMap<>();
    public Course findById(String id){ return byId.get(id);}
    public Course findByCode(String code){
        if (code == null){
            return null;
        }
        String id = codeToId.get(code.trim().toUpperCase(Locale.ROOT));
        return id == null ? null : byId.get(id);
    }
    public List<Course> findAll() { return new ArrayList<>(byId.values());}
    public void save(Course c){
        Objects.requireNonNull(c, "Course");
        String key = c.getCode().trim().toUpperCase(Locale.ROOT);
        String existingId = codeToId.get(key);
        if(existingId != null && !existingId.equals(c.getId()))
            throw new IllegalArgumentException("Course code already in use: "+c.getCode());
        byId.put(c.getId(), c);
        codeToId.put(key, c.getId());
    }
    public boolean deleteById(String id){
        Course removed = byId.remove(id);
        if (removed != null){
            codeToId.remove(removed.getCode().trim().toUpperCase(Locale.ROOT));
            return true;
        }
        return false;
    }
}
