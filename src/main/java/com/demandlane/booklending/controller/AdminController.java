package com.demandlane.booklending.controller;

import com.demandlane.booklending.model.request.AdminRegisterRequest;
import com.demandlane.booklending.model.response.LoginResponse;
import com.demandlane.booklending.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin management endpoints")
public class AdminController {
    
    private final AdminService adminService;
    
    @PostMapping("/register")
    @Operation(
        summary = "Register new admin user",
        description = "Create a new admin user. Requires X-Admin-Secret header with valid secret key."
    )
    public ResponseEntity<LoginResponse> registerAdmin(
            @Valid @RequestBody AdminRegisterRequest request,
            @Parameter(description = "Admin secret key", required = true)
            @RequestHeader("X-Admin-Secret") String adminSecret
    ) {
        LoginResponse response = adminService.registerAdmin(request, adminSecret);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
