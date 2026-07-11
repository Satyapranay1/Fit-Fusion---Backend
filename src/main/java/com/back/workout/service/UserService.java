package com.back.workout.service;

import com.back.workout.model.User;
import com.back.workout.repo.UserRepo;
import com.back.workout.security.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
@RequiredArgsConstructor
public class UserService {
    private final JwtUtils jwtUtils;
    private final UserRepo userRepo;
    public Optional<User> getUserFromRequest(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return Optional.empty();
        }

        try {
            String token = header.substring(7); // remove "Bearer "
            Integer userId = jwtUtils.extractUserId(token);
            return userRepo.findById(Long.valueOf(userId));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
