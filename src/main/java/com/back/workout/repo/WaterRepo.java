package com.back.workout.repo;

import com.back.workout.model.WaterIntake;
import com.back.workout.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface WaterRepo extends JpaRepository<WaterIntake, Long> {
    List<WaterIntake> findByUser(User user);
    List<WaterIntake> findByUserAndDate(User user, LocalDate date);

    List<WaterIntake> findByUserAndDateBetween(User user, LocalDate start, LocalDate end);
}