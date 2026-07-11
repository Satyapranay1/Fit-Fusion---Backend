package com.back.workout.controller;

import com.back.workout.model.CustomWorkout;
import com.back.workout.model.User;
import com.back.workout.repo.CustomWorkoutRepo;
import com.back.workout.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/custom")
@RequiredArgsConstructor
public class CustomWorkoutController {
    private final UserService userService;
    private final CustomWorkoutRepo customWorkoutRepo;

    // ✅ ADD custom workout
    @PostMapping("/add")
    public ResponseEntity<?> createWorkout(HttpServletRequest request, @RequestBody CustomWorkout customWorkout) {
        User user = userService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        customWorkout.setUser(user);
        CustomWorkout saved = customWorkoutRepo.save(customWorkout);
        return ResponseEntity.ok(saved);
    }

    // ✅ UPDATE custom workout
    @PatchMapping("/update/{id}")
    public ResponseEntity<?> updateWorkout(HttpServletRequest request, @PathVariable Integer id, @RequestBody CustomWorkout customWorkout) {
        User user = userService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        CustomWorkout exist = customWorkoutRepo.findById(Long.valueOf(id)).orElse(null);
        if (exist == null || !exist.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(404).body("Workout not found or not owned by this user");
        }

        if (customWorkout.getWorkoutName() != null) exist.setWorkoutName(customWorkout.getWorkoutName());
        if (customWorkout.getDescription() != null) exist.setDescription(customWorkout.getDescription());
        if (customWorkout.getSets() != null) exist.setSets(customWorkout.getSets());
        if (customWorkout.getReps() != null) exist.setReps(customWorkout.getReps());
        if (customWorkout.getExerciseName() != null) exist.setExerciseName(customWorkout.getExerciseName());
        if (customWorkout.getType() != null) exist.setType(customWorkout.getType());

        CustomWorkout updated = customWorkoutRepo.save(exist);
        return ResponseEntity.ok(updated);
    }

    // ✅ DELETE custom workout
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteWorkout(HttpServletRequest request, @PathVariable Integer id) {
        User user = userService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        CustomWorkout curr = customWorkoutRepo.findById(Long.valueOf(id)).orElse(null);
        if (curr == null || !curr.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(404).body("Workout not found or not owned by this user");
        }

        customWorkoutRepo.delete(curr);
        return ResponseEntity.ok("Workout deleted successfully");
    }

    @GetMapping("/get")
    public ResponseEntity<?> getWorkouts(HttpServletRequest request) {
        User user = userService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        List<CustomWorkout> customWorkouts = customWorkoutRepo.findByUser(user);
        return ResponseEntity.ok(customWorkouts);
    }
}
