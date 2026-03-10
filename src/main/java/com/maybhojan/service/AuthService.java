package com.maybhojan.service;

import com.maybhojan.dto.LoginRequest;
import com.maybhojan.dto.RegisterRequest;
import com.maybhojan.model.Role;
import com.maybhojan.model.User;
import com.maybhojan.repository.UserRepository;
import com.maybhojan.security.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    // ================= REGISTER =================
    public String register(RegisterRequest request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return "User already exists";
        }

        Role userRole = Role.valueOf(request.getRole().toUpperCase());

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole(userRole);

        // 🔒 Verification Logic
        if (userRole == Role.PROVIDER || userRole == Role.DELIVERY_PARTNER) {
            user.setVerified(false);
            user.setVerificationStatus("PENDING");
        } else {
            user.setVerified(true);
            user.setVerificationStatus("APPROVED");
        }

        userRepository.save(user);

        return "Registration successful. Awaiting approval if required.";
    }


    // ================= LOGIN =================
    public String login(LoginRequest request) {

        // Authenticate user
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // Fetch user
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 🚨 Block unapproved provider or delivery partner
        if ((user.getRole() == Role.PROVIDER || 
             user.getRole() == Role.DELIVERY_PARTNER)
                && !user.isVerified()) {

            throw new RuntimeException(
                    "Account not approved by admin yet"
            );
        }

        // Generate JWT
        return jwtUtil.generateToken(
                user.getEmail(),
                user.getRole().name()
        );
    }
}