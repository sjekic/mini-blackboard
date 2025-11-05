package miniBlackboard.model;

public class Admin extends User{
    //
    public Admin(String id, String name, String email, char[] originalPassword){
        super(id, name, email, originalPassword);
    }
    public Admin(String id, String name, String email, String hashedPassword){
        super(id, name, email, hashedPassword);
    }
}
