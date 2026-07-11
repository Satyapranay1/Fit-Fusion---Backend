package com.back.workout.repo;

import com.back.workout.model.Goal;
import com.back.workout.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GoalRepo extends JpaRepository<Goal, Long> {
    List<Goal> findByUser(User user);
}
