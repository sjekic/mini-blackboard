package miniBlackboard.repo;

import miniBlackboard.model.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.Array;
import java.util.*;

public class FileUserRepo implements UserRepo{
    private final File file;
    private final Map<String, User> byId = new HashMap<>();
    private final Map<String, String> emailToId = new HashMap<>();

    public FileUserRepo(File file){
        this.file = file;
        if(file.getParentFile() != null) file.getParentFile().mkdirs();
        load();
    }
    @Override
    public synchronized User findById(String id) {return byId.get(id);}
    @Override
    public synchronized User findByEmail(String email){
        String key = norm(email);
        String id = emailToId.get(key);
        return id == null ? null : byId.get(id);
    }
    @Override
    public synchronized void save(User user){
        Objects.requireNonNull(user);
        String key = norm(user.getEmail());
        String existing = emailToId.get(key);
        if (existing != null && !existing.equals(user.getId()))
            throw new IllegalArgumentException("Email already in use: "+ user.getEmail());
        byId.put(user.getId(), user);
        emailToId.put(key, user.getId());
        flush();
    }
    @Override
    public synchronized boolean deleteById(String id){
        User removed = byId.remove(id);
        if(removed != null){
            emailToId.remove(norm(removed.getEmail()));
            flush();
            return true;
        }
        return false;
    }
    @Override
    public synchronized List<User> findAll(){
        return new ArrayList<User>(byId.values());
    }
    private void load(){
        if(!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))){
            String line;
            while((line=br.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] p = line.split(",", -1);
                if (p.length != 5) throw new IllegalStateException("Bad row :" + line);
                String type = p[0], id = p[1], name = p[2], email = p[3], hash = p[4];
                User u = switch (type) {
                    case "ADMIN" -> new Admin(id, name, email, hash);
                    case "TEACHER" -> new Teacher(id, name, email, hash);
                    case "STUDENT" -> new Student(id, name, email, hash);
                    default -> throw new IllegalStateException("Unknown type " + type);
                };
                byId.put(id, u);
                emailToId.put(norm(email), id);
                }
            }catch (IOException e){
                throw new IllegalStateException("Failed to load users", e);
            }
        }
        private void flush(){
            try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file, false), StandardCharsets.UTF_8))){
                pw.println("# type, id, name, email, hashedPassword");
                for(User u: byId.values()){
                    String type = (u instanceof Admin) ? "ADMIN"
                            : (u instanceof Teacher) ? "TEACHER" : "STUDENT";
                    pw.printf("%s,%s,%s,%s,%s%n", type, safe(u.getId()), safe(u.getName()), safe(u.getEmail()), safe(u.getHashedPassword()));
                    }
                }catch (IOException e){
                    throw new IllegalStateException("Failed to save users", e);
            }
        }
        private static String norm(String email){
            if(email==null) return null;
            email = email.trim();
            int at = email.lastIndexOf('@');
            if(at<0)return email;
            return email.substring(0, at) + '@' + email.substring(at+1).toLowerCase(Locale.ROOT);
        }
        private static String safe(String s) {
            return s == null ? "" : s.replace(",", " ");
        }
}

