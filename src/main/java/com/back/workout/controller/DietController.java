package com.back.workout.controller;


import com.back.workout.model.Diet;
import com.back.workout.model.User;
import com.back.workout.repo.DietRepo;
import com.back.workout.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.io.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/diet")
public class DietController {

    private final DietRepo dietRepository;
    private final UserService userService;

    public DietController(DietRepo dietRepository, UserService userService) {
        this.dietRepository = dietRepository;
        this.userService = userService;
    }

    @PostMapping(value = "/generate", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> generateDiet(@RequestBody Map<String, Object> requestData, HttpServletRequest request) {
        try {
            User user = userService.getUserFromRequest(request).orElse(null);

            // URL of your deployed Python API
            String pythonApiUrl = "https://diet-plan-app-zihp.onrender.com/predict_diet"; // update with your actual ML app URL

            // Send request to Python API
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestData, headers);
            ResponseEntity<Map> pythonResponse = restTemplate.postForEntity(pythonApiUrl, entity, Map.class);

            if (pythonResponse.getStatusCode() != HttpStatus.OK) {
                return ResponseEntity.status(500).body(Map.of("error", "Python API error", "details", pythonResponse.getBody()));
            }

            Map<String, Object> result = pythonResponse.getBody();

            // Map input + ML output to entity
            Diet diet = new Diet();
            diet.setAge(((Number) requestData.get("Age")).intValue());
            diet.setGender((String) requestData.get("Gender"));
            diet.setWeightKg(((Number) requestData.get("Weight_kg")).doubleValue());
            diet.setHeightCm(((Number) requestData.get("Height_cm")).doubleValue());
            diet.setBmi(((Number) requestData.get("BMI")).doubleValue());
            diet.setDiseaseType((String) requestData.get("Disease_Type"));
            diet.setPhysicalActivityLevel((String) requestData.get("Physical_Activity_Level"));
            diet.setDailyCaloricIntake(((Number) requestData.get("Daily_Caloric_Intake")).doubleValue());
            diet.setDietaryRestrictions((String) requestData.get("Dietary_Restrictions"));
            diet.setAllergies((String) requestData.get("Allergies"));
            diet.setPreferredCuisine((String) requestData.get("Preferred_Cuisine"));
            diet.setWeeklyExerciseHours(((Number) requestData.get("Weekly_Exercise_Hours")).doubleValue());
            diet.setDietType((String) result.get("diet_type"));
            diet.setPlanJson(result);
            diet.setUser(user);
            diet.setCreatedAt(Instant.now());

            Diet savedDiet = dietRepository.save(diet);

            Map<String, Object> response = new LinkedHashMap<>(result);
            response.put("diet_id", savedDiet.getId());
            response.put("created_at", savedDiet.getCreatedAt());
            response.put("user_id", user.getId());
            response.put("message", "Diet plan generated and saved successfully!");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllDiets(HttpServletRequest request) {
        try {
            User user = userService.getUserFromRequest(request).orElse(null);
            List<Diet> diets = dietRepository.findByUser(user);
            return ResponseEntity.ok(diets);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/plan")
    public ResponseEntity<?> getUserDietPlan(HttpServletRequest request) {
        User user = userService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }

        Diet plan = dietRepository.findTopByUserOrderByCreatedAtDesc(user);
        return ResponseEntity.ok(plan);
    }

}
