package com.demandlane.booklending.service;

import com.demandlane.booklending.exception.DuplicateResourceException;
import com.demandlane.booklending.model.entity.Member;
import com.demandlane.booklending.model.entity.User;
import com.demandlane.booklending.model.request.LoginRequest;
import com.demandlane.booklending.model.request.RegisterRequest;
import com.demandlane.booklending.model.response.LoginResponse;
import com.demandlane.booklending.repository.MemberRepository;
import com.demandlane.booklending.repository.UserRepository;
import com.demandlane.booklending.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final MemberRepository memberRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    
    public LoginResponse login(LoginRequest request) {
        log.info("Login attempt for user: {}", request.username());
        
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.username());
        String token = jwtUtil.generateToken(userDetails);
        
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        log.info("Login successful for user: {}", request.username());
        
        return new LoginResponse(token, user.getUsername(), user.getRole().name());
    }
    
    @Transactional
    public LoginResponse register(RegisterRequest request) {
        log.info("Member registration attempt for user: {}", request.username());
        
        // Check if username already exists
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new DuplicateResourceException("Username already exists");
        }
        
        // Validate required fields for member registration
        if (request.name() == null || request.name().isEmpty()) {
            throw new RuntimeException("Name is required for member registration");
        }
        if (request.email() == null || request.email().isEmpty()) {
            throw new RuntimeException("Email is required for member registration");
        }
        
        // Check if email already exists
        if (memberRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already exists");
        }
        
        // Create new user with MEMBER role (hardcoded for security)
        User user = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role(User.Role.MEMBER)
                .build();
        
        User savedUser = userRepository.save(user);
        log.info("Member user registered successfully: {}", request.username());
        
        // Automatically create a Member record
        Member member = Member.builder()
                .name(request.name())
                .email(request.email())
                .user(savedUser)
                .build();
        memberRepository.save(member);
        log.info("Member record created for user: {} with email: {}", request.username(), request.email());
        
        // Auto-login after registration
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.username());
        String token = jwtUtil.generateToken(userDetails);
        
        return new LoginResponse(token, savedUser.getUsername(), savedUser.getRole().name());
    }
}
