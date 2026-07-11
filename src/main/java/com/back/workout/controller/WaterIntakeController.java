package com.back.workout.controller;


import com.back.workout.model.User;
import com.back.workout.model.WaterIntake;
import com.back.workout.repo.WaterRepo;
import com.back.workout.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/water")
@RequiredArgsConstructor
public class WaterIntakeController {
    private final UserService userService;
    private final WaterRepo waterRepo;

    @PostMapping("/add")
    public ResponseEntity<?> addWaterIntake(HttpServletRequest request, @RequestBody WaterIntake waterIntake) {
        User user = userService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }
        waterIntake.setUser(user);
        WaterIntake saved = waterRepo.save(waterIntake);
        return ResponseEntity.ok(saved);
    }

    @PatchMapping("/update/{id}")
    public ResponseEntity<?> updateWaterIntake(
            @PathVariable Long id,
            HttpServletRequest request,
            @RequestBody WaterIntake waterIntake
    ) {
        User user = userService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }

        WaterIntake existing = waterRepo.findById(id).orElse(null);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Water intake record not found");
        }

        if (!existing.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        if (waterIntake.getAmountLiters() != null) {
            existing.setAmountLiters(waterIntake.getAmountLiters());
        }

        waterRepo.save(existing);
        return ResponseEntity.ok(existing);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteWaterIntake(HttpServletRequest request,@PathVariable Integer id) {
        User user = userService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }
        WaterIntake waterIntake = waterRepo.findById(Long.valueOf(id)).orElseThrow(() -> new RuntimeException("Water Intake not found"));
        waterRepo.delete(waterIntake);
        return ResponseEntity.ok(waterIntake);
    }

    @GetMapping("/list")
    public ResponseEntity<?> getWaterByDateRange(
            HttpServletRequest request,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        User user = userService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }

        LocalDate start = startDate != null ? LocalDate.parse(startDate) : LocalDate.now().minusDays(6);
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();

        List<WaterIntake> records = waterRepo.findByUserAndDateBetween(user, start, end);
        return ResponseEntity.ok(records);
    }





}
