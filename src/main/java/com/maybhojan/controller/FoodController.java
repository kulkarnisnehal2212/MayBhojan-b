package com.maybhojan.controller;

import com.maybhojan.dto.FoodResponse;
import com.maybhojan.model.*;
import com.maybhojan.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/food")
public class FoodController {

    private final FoodRepository foodRepository;
    private final UserRepository userRepository;

    public FoodController(FoodRepository foodRepository, UserRepository userRepository) {
        this.foodRepository = foodRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/add")
    public String addFood(@RequestBody Food food, Authentication authentication) {

        User provider = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!provider.isVerified()) {
            return "Your account is not verified yet.";
        }

        food.setProvider(provider);
        foodRepository.save(food);

        return "Food added successfully";
    }

    @GetMapping("/my-menu")
    public List<FoodResponse> getMyMenu(Authentication authentication) {

        User provider = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Provider not found"));

        return foodRepository.findByProvider(provider)
                .stream()
                .map(food -> new FoodResponse(
                        food.getId(),
                        food.getName(),
                        food.getCategory(),
                        food.getDescription(),
                        food.getPrice(),
                        food.getIsAvailable()
                ))
                .toList();
    }

    @GetMapping("/food/all")
    public List<Food> getAllAvailableFood() {
        return foodRepository.findByIsAvailableTrue();
    }
}
