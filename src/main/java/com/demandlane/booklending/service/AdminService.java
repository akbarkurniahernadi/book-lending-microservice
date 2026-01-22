package com.demandlane.booklending.service;

import com.demandlane.booklending.exception.DuplicateResourceException;
import com.demandlane.booklending.model.entity.User;
import com.demandlane.booklending.model.request.AdminRegisterRequest;
import com.demandlane.booklending.model.response.LoginResponse;
import com.demandlane.booklending.repository.UserRepository;
import com.demandlane.booklending.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    
    @Value("${app.admin.secret-key}")
    private String adminSecretKey;
    
    @Transactional
    public LoginResponse registerAdmin(AdminRegisterRequest request, String providedSecretKey) {
        log.info("Admin registration attempt for username: {}", request.username());
        
        // Validate secret key
        if (!adminSecretKey.equals(providedSecretKey)) {
            log.warn("Invalid admin secret key provided for username: {}", request.username());
            throw new SecurityException("Invalid admin secret key");
        }
        
        // Check if username already exists
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new DuplicateResourceException("Username already exists");
        }
        
        // Create admin user
        User adminUser = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role(User.Role.ADMIN)
                .build();
        
        User savedUser = userRepository.save(adminUser);
        log.info("Admin user registered successfully: {}", request.username());
        
        // Auto-login after registration
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.username());
        String token = jwtUtil.generateToken(userDetails);
        
        return new LoginResponse(token, savedUser.getUsername(), savedUser.getRole().name());
    }
}
