package miniBlackboard.repo;

import miniBlackboard.model.User;
import java.util.*;

public class InMemoryUserRepo implements UserRepo{
    private final Map<String, User> byId = new HashMap<>();
    private final Map<String, String> emailToId = new HashMap<>();

    @Override
    public User findById(String id){
        return byId.get(id);
    }
    @Override
    public User findByEmail(String email){
        String key = normalize(email);
        String id = emailToId.get(key);
        return id == null ? null : byId.get(id);
    }
    @Override
    public void save(User user){
        String key = normalize(user.getEmail());
        String existingId = emailToId.get(key);
        if (existingId != null && !existingId.equals(user.getId())) {
            throw new IllegalArgumentException("This email is already used: "+ user.getEmail());
        }
        byId.put(user.getId(), user);
        emailToId.put(key, user.getId());
    }
    @Override
    public boolean deleteById(String id){
        User removed = byId.remove(id);
        if (removed != null){
            emailToId.remove(normalize(removed.getEmail()));
            return true;
        }
        return false;
    }
    @Override
    public List<User> findAll(){
        return new ArrayList<>(byId.values());
    }
    private static String normalize(String e){
        if(e == null) return null;
        e = e.trim();
        int at = e.lastIndexOf('@');
        if (at<0) return e;
        String local = e.substring(0,at);
        String domain = e.substring(at+1).toLowerCase(Locale.ROOT);
        return local + "@" + domain;
    }
}
