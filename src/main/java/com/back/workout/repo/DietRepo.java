package com.back.workout.repo;

import com.back.workout.model.Diet;
import com.back.workout.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DietRepo extends JpaRepository<Diet, Integer> {
    List<Diet> findByUser(User user);

    Diet findTopByUserOrderByCreatedAtDesc(User user);
}
