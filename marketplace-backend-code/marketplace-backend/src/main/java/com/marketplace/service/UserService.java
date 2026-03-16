package com.marketplace.service;

import com.marketplace.model.User;
import com.marketplace.repository.UserRepository;
import java.sql.SQLException;
import java.util.Optional;

public class UserService {

    private final UserRepository userRepo;

    public UserService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    /**
     * Registers a new user.
     * Validates that the email is not already in use before saving.
     */
    public User register(String name, String email, String rawPassword,
                         User.Role role, String address, String phone) throws SQLException {
        if (userRepo.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already registered: " + email);
        }
        String hashed = hashPassword(rawPassword);   // replace with BCrypt in production
        User user = new User(name, email, hashed, role, address, phone);
        return userRepo.save(user);
    }

    /**
     * Authenticates a user by email and password.
     * Returns the User if credentials are valid, empty otherwise.
     */
    public Optional<User> login(String email, String rawPassword) throws SQLException {
        Optional<User> found = userRepo.findByEmail(email);
        if (found.isPresent() && checkPassword(rawPassword, found.get().getPassword())) {
            return found;
        }
        return Optional.empty();
    }

    public Optional<User> getProfile(int userId) throws SQLException {
        return userRepo.findById(userId);
    }

    // -----------------------------------------------------------------
    // Password helpers (stub – swap for BCrypt in production)
    // -----------------------------------------------------------------
    private String hashPassword(String raw) {
        // TODO: replace with BCrypt.hashpw(raw, BCrypt.gensalt())
        return "hashed_" + raw;
    }

    private boolean checkPassword(String raw, String hashed) {
        // TODO: replace with BCrypt.checkpw(raw, hashed)
        return hashed.equals("hashed_" + raw);
    }
}
