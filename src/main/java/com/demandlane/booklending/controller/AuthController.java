package com.demandlane.booklending.controller;

import com.demandlane.booklending.model.request.LoginRequest;
import com.demandlane.booklending.model.request.RegisterRequest;
import com.demandlane.booklending.model.response.LoginResponse;
import com.demandlane.booklending.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication endpoints")
public class AuthController {
    private final AuthService authService;
    
    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticate user and get JWT token")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
    
    @PostMapping("/register")
    @Operation(
        summary = "Register new user", 
        description = """
            Create a new user account with automatic login.
            
            **For MEMBER role:**
            - Required fields: username, password, name, email
            - Automatically creates a member record in the members table
            - Member can borrow books
            
            **For ADMIN role:**
            - Required fields: username, password
            - Only creates user account (no member record)
            - Admin can manage the system
            
            **Default behavior:**
            - If role is not specified, defaults to MEMBER
            - Returns JWT token for immediate authentication
            
            **Example for MEMBER:**
            ```json
            {
              "username": "john",
              "password": "password123",
              "role": "MEMBER",
              "name": "John Doe",
              "email": "john.doe@example.com"
            }
            ```
            
            **Example for ADMIN:**
            ```json
            {
              "username": "admin",
              "password": "password123",
              "role": "ADMIN"
            }
            ```
            """
    )
    public ResponseEntity<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }
}
