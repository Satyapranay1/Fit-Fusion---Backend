package com.back.workout.repo;

import com.back.workout.model.ShoppingCart;
import com.back.workout.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShoppingRepo extends JpaRepository<ShoppingCart, Long> {

    // Find all items for a specific user
    List<ShoppingCart> findByUser(User user);
}