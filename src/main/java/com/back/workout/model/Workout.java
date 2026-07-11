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
@Table(name = "workouts")
public class Workout {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "weight")
    private Double weight;

    @Column(name = "height")
    private Double height;

    @Size(max = 50)
    @Column(name = "gender", length = 50)
    private String gender;

    @Column(name = "age")
    private Integer age;

    @Size(max = 100)
    @Column(name = "predicted_plan", length = 100)
    private String predictedPlan;

    @Column(name = "plan_json")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> planJson;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id")
    private User user;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "created_at")
    private Instant createdAt;
}