package miniBlackboard.model;

public class Student extends User{
    public Student(String id, String name, String email, char[] originalPassword){
        super(id, name, email, originalPassword);
    }
    public Student(String id, String name, String email, String hashedPassword){
        super(id, name, email, hashedPassword);
    }
}
