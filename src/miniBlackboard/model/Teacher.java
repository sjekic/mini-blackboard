package miniBlackboard.model;

public class Teacher extends User{
    public Teacher(String id, String name, String email, char[] newPassword){
        super(id, name, email, newPassword);
    }
    public Teacher(String id, String name, String email, String hashedPassword){
        super(id, name, email, hashedPassword);
    }
}
