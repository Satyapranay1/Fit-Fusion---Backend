package com.back.workout.controller;

import com.back.workout.model.Goal;
import com.back.workout.model.User;
import com.back.workout.repo.GoalRepo;
import com.back.workout.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {

    private final GoalRepo goalRepo;
    private final UserService userService; // for getUserFromRequest()

    // 🟢 Create Goal
    @PostMapping
    public ResponseEntity<Goal> createGoal(HttpServletRequest request, @RequestBody Goal goal) {
        User user = userService.getUserFromRequest(request).orElse(null);
        goal.setUser(user);
        Goal savedGoal = goalRepo.save(goal);
        return ResponseEntity.ok(savedGoal);
    }

    // 🔵 Get All Goals of Current User
    @GetMapping
    public ResponseEntity<List<Goal>> getGoals(HttpServletRequest request) {
        User user = userService.getUserFromRequest(request).orElse(null);
        List<Goal> goals = goalRepo.findByUser(user);
        return ResponseEntity.ok(goals);
    }

    // 🟠 Update Goal
    @PatchMapping("/{id}")
    public ResponseEntity<Goal> updateGoal(HttpServletRequest request, @PathVariable Long id, @RequestBody Goal updatedGoal) {
        User user = userService.getUserFromRequest(request).orElse(null);
        Goal goal = goalRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Goal not found"));

        if (!goal.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized to update this goal");
        }

        goal.setGoalType(updatedGoal.getGoalType());
        goal.setTargetValue(updatedGoal.getTargetValue());
        goal.setDeadline(updatedGoal.getDeadline());
        goal.setStatus(updatedGoal.getStatus());

        Goal savedGoal = goalRepo.save(goal);
        return ResponseEntity.ok(savedGoal);
    }

    // 🔴 Delete Goal
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteGoal(HttpServletRequest request, @PathVariable Long id) {
        User user = userService.getUserFromRequest(request).orElse(null);
        Goal goal = goalRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Goal not found"));

        if (!goal.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized to delete this goal");
        }

        goalRepo.delete(goal);
        return ResponseEntity.ok("Goal deleted successfully");
    }
}
