package com.back.workout.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;

@Getter
@Setter
@Entity
@Table(name = "diets")
public class Diet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "age")
    private Integer age;

    @Size(max = 50)
    @Column(name = "gender", length = 50)
    private String gender;

    @Column(name = "weight_kg")
    private Double weightKg;

    @Column(name = "height_cm")
    private Double heightCm;

    @Column(name = "bmi")
    private Double bmi;

    @Size(max = 100)
    @Column(name = "disease_type", length = 100)
    private String diseaseType;

    @Size(max = 100)
    @Column(name = "physical_activity_level", length = 100)
    private String physicalActivityLevel;

    @Column(name = "daily_caloric_intake")
    private Double dailyCaloricIntake;

    @Size(max = 100)
    @Column(name = "dietary_restrictions", length = 100)
    private String dietaryRestrictions;

    @Size(max = 100)
    @Column(name = "allergies", length = 100)
    private String allergies;

    @Size(max = 100)
    @Column(name = "preferred_cuisine", length = 100)
    private String preferredCuisine;

    @Column(name = "weekly_exercise_hours")
    private Double weeklyExerciseHours;

    @Size(max = 100)
    @Column(name = "diet_type", length = 100)
    private String dietType;

    @Column(name = "plan_json")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> planJson;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "created_at")
    private Instant createdAt;

}