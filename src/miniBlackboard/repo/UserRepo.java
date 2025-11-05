package miniBlackboard.repo;

import miniBlackboard.model.User;
import java.util.List;

public interface UserRepo {
    User findById(String id);
    User findByEmail(String email);
    void save(User user);
    boolean deleteById(String id);
    List<User> findAll();
}
