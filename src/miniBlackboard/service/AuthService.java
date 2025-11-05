package miniBlackboard.service;

import miniBlackboard.model.User;
import miniBlackboard.repo.UserRepo;

public class AuthService {
    private final UserRepo users;

    public AuthService(UserRepo users){
        this.users = users;
    }
    public User login(String email, char[] passwordAttempt) {
        User u = users.findByEmail(email);
        if (u == null) return null;
        return u.verifyPassword(passwordAttempt) ? u : null;
    }
}
