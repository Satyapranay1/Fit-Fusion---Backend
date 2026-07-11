package com.back.workout.repo;


import com.back.workout.model.User;
import com.back.workout.model.Workout;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkoutRepo extends JpaRepository<Workout, Long> {
    List<Workout> findByUser(User user);
}
