package com.maybhojan.controller;

import com.maybhojan.model.Food;
import com.maybhojan.model.User;
import com.maybhojan.repository.FoodRepository;
import com.maybhojan.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/provider")
public class ProviderController {

    private final UserRepository userRepository;
    private final FoodRepository foodRepository;

    public ProviderController(UserRepository userRepository,
                              FoodRepository foodRepository) {
        this.userRepository = userRepository;
        this.foodRepository = foodRepository;
    }

    // ======================
    // VIEW PROVIDER MENU
    // ======================
    @GetMapping("/foods")
    public List<Food> getMyFoods(Authentication authentication) {

        User provider = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Provider not found"));

        return foodRepository.findByProvider(provider);
    }

    // ======================
    // TOGGLE AVAILABILITY
    // ======================
    @PutMapping("/food/{id}/availability")
    public String updateAvailability(@PathVariable Long id,
                                     @RequestParam Boolean available,
                                     Authentication authentication) {

        User provider = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Provider not found"));

        Food food = foodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Food not found"));

        // Security check (VERY IMPORTANT)
        if (!food.getProvider().getId().equals(provider.getId())) {
            return "You are not authorized to modify this food";
        }

        food.setIsAvailable(available);
        foodRepository.save(food);

        if (available) {
            return "Food marked as AVAILABLE";
        } else {
            return "Food marked as UNAVAILABLE";
        }
    }
}