package com.back.workout.controller;

import com.back.workout.model.User;
import com.back.workout.model.Workout;
import com.back.workout.repo.WorkoutRepo;
import com.back.workout.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@RestController
@RequestMapping("/api/workout")
@RequiredArgsConstructor
public class WorkoutController {

    private final UserService userService;
    private final WorkoutRepo workoutRepo;

    @PostMapping(value = "/generate", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> generatePlan(@RequestBody Map<String, Object> requestData, HttpServletRequest request) {
        try {
            User user = userService.getUserFromRequest(request).orElse(null);
            System.out.println("Request Data Received: " + requestData);

            Object weightObj = requestData.getOrDefault("Weight", requestData.get("weight"));
            Object heightObj = requestData.getOrDefault("Height", requestData.get("height"));
            Object genderObj = requestData.getOrDefault("Gender", requestData.get("gender"));
            Object ageObj = requestData.getOrDefault("Age", requestData.get("age"));

            if (weightObj == null || heightObj == null || genderObj == null || ageObj == null) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Missing one or more required fields: Weight, Height, Gender, Age"
                ));
            }

            String flaskUrl = "https://workout-plan-app.onrender.com/generate_plan";

            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestData, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(flaskUrl, entity, Map.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                        "error", "Flask API call failed",
                        "status", response.getStatusCode().toString()
                ));
            }

            Map<String, Object> mlResult = response.getBody();

            Workout workout = new Workout();
            workout.setUser(user);
            workout.setWeight(Double.valueOf(weightObj.toString()));
            workout.setHeight(Double.valueOf(heightObj.toString()));
            workout.setGender(genderObj.toString());
            workout.setAge(Integer.valueOf(ageObj.toString()));
            workout.setPredictedPlan(mlResult.getOrDefault("predicted_category", "Unknown").toString());
            workout.setPlanJson(mlResult);
            workout.setCreatedAt(Instant.now());

            workoutRepo.save(workout);

            return ResponseEntity.ok(Map.of(
                    "message", "Workout generated and saved successfully",
                    "workout", workout,
                    "ml_output", mlResult
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "error", e.getMessage()
            ));
        }
    }


    @GetMapping("/user")
    public ResponseEntity<?> getUserWorkouts(HttpServletRequest request) {
        User user = userService.getUserFromRequest(request).orElse(null);
        List<Workout> workouts = workoutRepo.findByUser(user);
        return ResponseEntity.ok(workouts);
    }

    @GetMapping("/weekly")
    public ResponseEntity<?> getWeeklyWorkouts(HttpServletRequest request) {
        User user = userService.getUserFromRequest(request).orElse(null);
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));

        List<Workout> workouts = workoutRepo.findByUser(user);

        LocalDate today = LocalDate.now();
        Map<String, Long> weeklyData = new LinkedHashMap<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            long count = workouts.stream()
                    .filter(w -> w.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDate().equals(date))
                    .count();
            weeklyData.put(date.toString(), count);
        }

        return ResponseEntity.ok(weeklyData);
    }
}
