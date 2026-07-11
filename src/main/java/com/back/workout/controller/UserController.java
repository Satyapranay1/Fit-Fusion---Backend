package com.back.workout.controller;

import com.back.workout.dto.LoginRequest;
import com.back.workout.dto.RegisterRequest;
import com.back.workout.model.User;
import com.back.workout.repo.UserRepo;
import com.back.workout.security.JwtUtils;
import com.back.workout.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.authentication.AuthenticationManager;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class UserController {
    private final UserRepo userRepo;
    private final UserService userService;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest request) {
        if (userRepo.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().build();
        }
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        User savedUser = userRepo.save(user);
        return ResponseEntity.ok(Map.of(
                "message","User registered Successfully",
                "user", savedUser)
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            Optional<User> userOpt = userRepo.findByEmail(request.getEmail());
            if (userOpt.isEmpty() || !passwordEncoder.matches(request.getPassword(), userOpt.get().getPassword())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid credentials"));
            }

            User user = userOpt.get();
            String token = jwtUtils.generateToken(user.getId());
            return ResponseEntity.ok(Map.of(
                    "message", "Login successful",
                    "token", token,
                    "user", Map.of("id", user.getId(), "name", user.getName(), "email", user.getEmail())
            ));
        }
        catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid credentials"));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(HttpServletRequest request) {
        User user = userService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().build();
        }

        Map<String,Object> map = Map.of(
                "id",user.getId(),
                "name",user.getName(),
                "email",user.getEmail()
        );
        return ResponseEntity.ok(map);
    }

    @PatchMapping("/update")
    public ResponseEntity<?> updateProfile(HttpServletRequest request, @RequestBody User updatedUser) {
        User user = userService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Unauthorized"));
        }

        if (updatedUser.getEmail() != null && !updatedUser.getEmail().isEmpty()) {
            if (!updatedUser.getEmail().equals(user.getEmail()) &&
                    userRepo.findByEmail(updatedUser.getEmail()).isPresent()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", "Email already in use by another user"));
            }
            user.setEmail(updatedUser.getEmail());
        }

        if (updatedUser.getName() != null && !updatedUser.getName().isEmpty()) {
            user.setName(updatedUser.getName());
        }

        userRepo.save(user);

        return ResponseEntity.ok(Map.of(
                "message", "Profile updated successfully",
                "user", Map.of("id", user.getId(), "name", user.getName(), "email", user.getEmail())
        ));
    }

}
