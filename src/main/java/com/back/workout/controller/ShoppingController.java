package com.back.workout.controller;

import com.back.workout.model.ShoppingCart;
import com.back.workout.model.User;
import com.back.workout.repo.ShoppingRepo;
import com.back.workout.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class ShoppingController {
    private final UserService userService;
    private final ShoppingRepo  shoppingRepo;

    @PostMapping("/add")
    public ResponseEntity<ShoppingCart> addShoppingCart(HttpServletRequest request, @RequestBody ShoppingCart shoppingCart){
        User user = userService.getUserFromRequest(request).orElse(null);
        shoppingCart.setUser(user);
        ShoppingCart cart = shoppingRepo.save(shoppingCart);
        return ResponseEntity.ok(cart);
    }

    @PatchMapping("/update/{id}")
    public ResponseEntity<?> updateShoppingCart(HttpServletRequest request, @PathVariable Integer id, @RequestBody ShoppingCart shoppingCart){
        User user = userService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }
        ShoppingCart existing = shoppingRepo.findById(Long.valueOf(id)).orElse(null);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Water intake record not found");
        }

        if (!existing.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        if (shoppingCart.getUser()!=null) {
            existing.setUser(shoppingCart.getUser());
        }

        if (shoppingCart.getQuantity()!=null) {
            existing.setQuantity(shoppingCart.getQuantity());
        }

        shoppingRepo.save(existing);
        return  ResponseEntity.ok(existing);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteShoppingCart(HttpServletRequest request, @PathVariable Integer id){
        User user = userService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }
        ShoppingCart cart = shoppingRepo.findById(Long.valueOf(id)).orElse(null);
        if (cart == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Water intake record not found");
        }
        shoppingRepo.delete(cart);
        return ResponseEntity.ok(cart);
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllItems(HttpServletRequest request) {
        User user = userService.getUserFromRequest(request).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }
        return ResponseEntity.ok(shoppingRepo.findByUser(user));
    }


}
