package com.back.workout.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.type.SqlTypes;

@Getter
@Setter
@Entity
@Table(name = "workout_plans")
public class WorkoutPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id")
    private User user;

    @NotNull
    @Column(name = "input_data", nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    private java.util.Map<java.lang.String, java.lang.Object> inputData;

    @NotNull
    @Column(name = "plan_data", nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    private java.util.Map<java.lang.String, java.lang.Object> planData;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "created_at")
    private java.time.Instant createdAt;

}