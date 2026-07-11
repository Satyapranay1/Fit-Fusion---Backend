package com.back.workout.repo;

import com.back.workout.model.CustomWorkout;
import com.back.workout.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CustomWorkoutRepo extends JpaRepository<CustomWorkout, Long> {
    List<CustomWorkout> findByUser(User user);
}
