package com.maybhojan.controller;

import com.maybhojan.model.*;
import com.maybhojan.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;

    public AdminController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PutMapping("/verify/{id}")
    public String verifyProvider(@PathVariable Long id) {

        User provider = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (provider.getRole() != Role.PROVIDER) {
            return "This user is not a provider";
        }

        provider.setVerified(true);
        provider.setVerificationStatus("APPROVED");

        userRepository.save(provider);

        return "Provider verified successfully";
    }
    @PutMapping("/approve-delivery/{id}")
    public String approveDelivery(@PathVariable Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.DELIVERY_PARTNER) {
            return "User is not a delivery partner";
        }

        user.setVerified(true);
        userRepository.save(user);

        return "Delivery partner approved successfully";
    }

    @PutMapping("/reject/{id}")
    public String rejectProvider(@PathVariable Long id) {

        User provider = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        provider.setVerified(false);
        provider.setVerificationStatus("REJECTED");

        userRepository.save(provider);

        return "Provider rejected";
    }
}
