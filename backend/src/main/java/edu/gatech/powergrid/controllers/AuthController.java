package edu.gatech.powergrid.controllers;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.gatech.powergrid.model.Role;
import edu.gatech.powergrid.model.User;
import edu.gatech.powergrid.repository.UserRepository;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3001")
public class AuthController {
    private final UserRepository users;

    public AuthController(UserRepository users) {
        this.users = users;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Credentials request) {
        if (request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Username and password are required."));
        }

        String username = request.username().trim();

        if (users.existsByUsername(username)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Username is already taken."));
        }

        User user = users.save(new User(username, request.password(), Role.CUSTOMER));
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new UserResponse(user.getUserId(), user.getUsername(), user.getRole()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Credentials request) {
        String username = request.username() == null ? "" : request.username().trim();
        User user = users.findByUsername(username).orElse(null);

        if (user == null || !user.getPassword().equals(request.password())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Incorrect username or password."));
        }

        return ResponseEntity.ok(
                new UserResponse(user.getUserId(), user.getUsername(), user.getRole())
        );
    }

    public record Credentials(String username, String password) {}

    public record UserResponse(Integer userId, String username, Role role) {}
}
