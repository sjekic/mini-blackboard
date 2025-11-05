package miniBlackboard.service;

import miniBlackboard.model.*;
import miniBlackboard.repo.UserRepo;

public class AdminService {
    private final UserRepo users;
    private final UserFactory factory;
    public AdminService(UserRepo users, UserFactory factory){
        this.users = users;
        this.factory = factory;
    }
    public Admin createAdmin(String n, String e, char[] p){
        var u = factory.newAdmin(n,e,p);
        users.save(u);
        return u;
    }
    public Teacher createTeacher(String n, String e, char[] p){
        var u = factory.newTeacher(n,e,p);
        users.save(u);
        return u;
    }
    public Teacher updateTeacher(String id, String newName, String newEmail, char[] newPasswordOrNull){
        User u = users.findById(id);
        if (!(u instanceof Teacher t)) throw new IllegalArgumentException("Not a teacher: " + id);
        if (newName != null) t.setName(newName);
        if (newEmail != null) t.setEmail(newEmail);
        if (newPasswordOrNull != null) t.setNewPassword(newPasswordOrNull);
        users.save(t);
        return t;
    }

    public Student createStudent(String n, String e, char[] p){
        var u = factory.newStudent(n,e,p);
        users.save(u);
        return u;
    }

    public Student updateStudent(String id, String newName, String newEmail, char[] newPasswordOrNull){
        User u = users.findById(id);
        if (!(u instanceof Student s)) throw new IllegalArgumentException("Not a student: "+id);
        if (newName != null) s.setName(newName);
        if (newEmail != null) s.setEmail(newEmail);
        if (newPasswordOrNull != null) s.setNewPassword(newPasswordOrNull);
        users.save(s);
        return s;
    }
    public boolean deleteUser(String id){
        return users.deleteById(id);
    }
    public boolean updateUserName(String id, String newName){
        User u = users.findById(id);
        if(u==null){
            return false;
        }
        u.setName(newName);
        users.save(u);
        return true;
    }
    public boolean updateByEmail(String id, String newEmail){
        User u = users.findById(id);
        if(u==null){
            return false;
        }
        u.setEmail(newEmail);
        users.save(u);
        return true;
    }
}
