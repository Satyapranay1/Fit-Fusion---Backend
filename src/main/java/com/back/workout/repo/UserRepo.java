package com.back.workout.repo;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.back.workout.model.User;

public interface UserRepo extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findById(Long id);
}
