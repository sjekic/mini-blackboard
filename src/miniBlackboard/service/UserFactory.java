package miniBlackboard.service;

import miniBlackboard.model.*;
import miniBlackboard.persist.Counters;
import miniBlackboard.util.Ids;

public final class UserFactory {
    private final Counters counters;
    public UserFactory(Counters counters){
        this.counters = counters;
    }
    public Admin newAdmin(String name, String email, char[] originalPassword){
        String id = Ids.fmt('A', counters.next('A'));
        return new Admin(id, name, email, originalPassword);
    }
    public Teacher newTeacher(String name, String email, char[] originalPassword){
        String id = Ids.fmt('T', counters.next('T'));
        return new Teacher(id, name, email, originalPassword);
    }
    public Student newStudent(String name, String email, char[] originalPassword){
        String id = Ids.fmt('S', counters.next('S'));
        return new Student(id, name, email, originalPassword);
    }
}
