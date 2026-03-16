package com.marketplace.controller;

import com.marketplace.model.User;
import com.marketplace.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

/**
 * REST Controller for user registration, login, and profile.
 *
 * Endpoints:
 *   POST /api/auth/register
 *   POST /api/auth/login
 *   GET  /api/users/{userId}
 */
@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** POST /api/auth/register
     *  Body: { "name","email","password","role","address","phone" }
     */
    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        try {
            User.Role role = User.Role.valueOf(body.getOrDefault("role", "CUSTOMER").toUpperCase());
            User created = userService.register(
                body.get("name"),
                body.get("email"),
                body.get("password"),
                role,
                body.get("address"),
                body.get("phone")
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    /** POST /api/auth/login
     *  Body: { "email", "password" }
     */
    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        try {
            Optional<User> user = userService.login(body.get("email"), body.get("password"));
            if (user.isPresent()) {
                return ResponseEntity.ok(user.get());
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                 .body(Map.of("error", "Invalid email or password."));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    /** GET /api/users/{userId} */
    @GetMapping("/users/{userId}")
    public ResponseEntity<?> getProfile(@PathVariable int userId) {
        try {
            Optional<User> user = userService.getProfile(userId);
            return user.<ResponseEntity<?>>map(ResponseEntity::ok)
                       .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                                                      .body(Map.of("error", "User not found.")));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }
}
