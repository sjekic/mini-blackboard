package miniBlackboard.model;

import java.util.Objects;
import java.util.regex.Pattern;
import java.util.Arrays;
import miniBlackboard.security.Hashes;

public abstract class User {
    // here I used RegEx to put certain constraints for the name and email
    private static final Pattern NAME_RE = Pattern.compile("^[A-Za-zÀ-ÖØ-öø-ÿ'\\-]+(\\s+[A-Za-zÀ-ÖØ-öø-ÿ'\\-]+)+$");
    // the name needs to contain only letters from a to z and be 2 to 40 characters long
    private static final Pattern EMAIL_RE = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    // I set the id to be a final variable in order to ensure the id of the user can't be modified, this is also the reason
    //why there is no setter for the id, it is set only once in the constructor and that's it


    private final String id;
    private String name;
    private String email;
    // the hashedPassword is being stored, not the original that is not hashed because of security reasons
    private String hashedPassword;

    protected User(String generatedId, String name, String email, char[] originalPassword) {
        //by making the User constructor protected we ensure that it is only called
        //by the subclasses and not the class itself (which is already implied by
        //the class being abstract)
        this.id = Objects.requireNonNull(generatedId, "Generated ID");
        setName(name);
        setEmail(email);
        setNewPassword(originalPassword);
    }

    protected User(String persistedId, String name, String email, String hashedPassword){
        this.id = Objects.requireNonNull(persistedId, "Persisted ID");
        setName(name);
        setEmail(email);
        this.hashedPassword = Objects.requireNonNull(hashedPassword, "Hashed password");
    }

    public String getId() {return id;}
    public String getName() {return name;}
    public String getEmail(){return email;}
    public String getHashedPassword(){return hashedPassword;}

    public void setName(String name) {
        String n = requireNonBlank(name, "Name required").trim();
        if (!NAME_RE.matcher(n).matches()){
            throw new IllegalArgumentException("Provide first and last name");
        }
        this.name = n.replaceAll("\\s", " ").trim();
    }
    public String getFirstName(){
        String[] parts = this.name.split("\\s+");
        return parts[0];
    }
    public String getLastName(){
        String[] parts = this.name.split("\\s+");
        return parts[parts.length -1];
    }

    public void setEmail(String email){
        String e = requireNonBlank(email, "Email required").trim();
        if (!EMAIL_RE.matcher(e).matches()){
            throw new IllegalArgumentException("Email must contain '@'");
        }
        this.email = e;
    }

    public void setNewPassword(char[] newPassword){
        Objects.requireNonNull(newPassword, "Password required");
        if (newPassword.length<8){
            throw new IllegalArgumentException("The password needs to be longer than 8 characters");
        }
        this.hashedPassword = Hashes.sha256(newPassword);
        Arrays.fill(newPassword, '\0');
    }

    public boolean verifyPassword(char[] attempt) {
        boolean ok = Hashes.verify(attempt, this.hashedPassword);
        Arrays.fill(attempt, '\0');
        return ok;
    }

    private static String requireNonBlank(String s, String field){
        if (s == null || s.isBlank()) {
            throw new IllegalArgumentException(field + "required");
        }
        return s;
    }
}
