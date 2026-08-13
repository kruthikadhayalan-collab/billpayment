package com.rupaiya.backend.controller;

import com.rupaiya.backend.dao.SessionDao;
import com.rupaiya.backend.dao.UserDao;
import com.rupaiya.backend.dto.AuthDtos.*;
import com.rupaiya.backend.model.User;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserDao userDao;
    private final SessionDao sessionDao;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserDao userDao, SessionDao sessionDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.sessionDao = sessionDao;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        if (userDao.emailExists(req.email)) {
            return ResponseEntity.status(409).body(new ErrorResponse("An account with that email already exists."));
        }

        User user = new User(
                UUID.randomUUID().toString(),
                req.name,
                req.email,
                req.phone,
                passwordEncoder.encode(req.password),   // never store the raw password
                "CUSTOMER",
                req.city,
                req.state,
                req.pinCode
        );
        userDao.insert(user);

        String token = sessionDao.createSession(user.getId());
        return ResponseEntity.ok(new AuthResponse(token, user.getName(), user.getEmail(), user.getRole()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        Optional<User> userOpt = userDao.findByEmail(req.email);

        if (userOpt.isEmpty() || !passwordEncoder.matches(req.password, userOpt.get().getPasswordHash())) {
            return ResponseEntity.status(401).body(new ErrorResponse("Invalid email or password."));
        }

        User user = userOpt.get();
        String token = sessionDao.createSession(user.getId());
        return ResponseEntity.ok(new AuthResponse(token, user.getName(), user.getEmail(), user.getRole()));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String token) {
        sessionDao.deleteSession(token.replace("Bearer ", ""));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader("Authorization") String token) {
        Optional<String> userId = sessionDao.resolveUserId(token.replace("Bearer ", ""));
        if (userId.isEmpty()) {
            return ResponseEntity.status(401).body(new ErrorResponse("Session expired. Please log in again."));
        }
        Optional<User> user = userDao.findById(userId.get());
        if (user.isEmpty()) {
            return ResponseEntity.status(401).body(new ErrorResponse("Session expired. Please log in again."));
        }
        return ResponseEntity.ok(new AuthResponse(null, user.get().getName(), user.get().getEmail(), user.get().getRole()));
    }
}
