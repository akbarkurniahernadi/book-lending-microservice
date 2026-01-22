package com.demandlane.booklending.service;

import com.demandlane.booklending.exception.DuplicateResourceException;
import com.demandlane.booklending.model.entity.User;
import com.demandlane.booklending.model.request.AdminRegisterRequest;
import com.demandlane.booklending.model.response.LoginResponse;
import com.demandlane.booklending.repository.UserRepository;
import com.demandlane.booklending.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @Mock
    private UserDetailsService userDetailsService;
    
    @Mock
    private JwtUtil jwtUtil;
    
    @InjectMocks
    private AdminService adminService;
    
    private AdminRegisterRequest adminRequest;
    private User adminUser;
    private String validSecretKey = "test-secret-key";
    
    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(adminService, "adminSecretKey", validSecretKey);
        
        adminRequest = new AdminRegisterRequest("admin", "admin123");
        
        adminUser = User.builder()
                .id(1L)
                .username("admin")
                .password("encoded_password")
                .role(User.Role.ADMIN)
                .build();
    }
    
    @Test
    void registerAdmin_WithValidSecretKey_ShouldCreateAdmin() {
        // Arrange
        when(userRepository.findByUsername(adminRequest.username())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(adminRequest.password())).thenReturn("encoded_password");
        when(userRepository.save(any(User.class))).thenReturn(adminUser);
        when(userDetailsService.loadUserByUsername(adminRequest.username())).thenReturn(mock(UserDetails.class));
        when(jwtUtil.generateToken(any(UserDetails.class))).thenReturn("jwt-token");
        
        // Act
        LoginResponse response = adminService.registerAdmin(adminRequest, validSecretKey);
        
        // Assert
        assertNotNull(response);
        assertEquals("admin", response.username());
        assertEquals("ADMIN", response.role());
        assertEquals("jwt-token", response.token());
        verify(userRepository).save(any(User.class));
    }
    
    @Test
    void registerAdmin_WithInvalidSecretKey_ShouldThrowException() {
        // Arrange
        String invalidSecretKey = "wrong-secret-key";
        
        // Act & Assert
        assertThrows(SecurityException.class, 
            () -> adminService.registerAdmin(adminRequest, invalidSecretKey));
        verify(userRepository, never()).save(any());
    }
    
    @Test
    void registerAdmin_WithExistingUsername_ShouldThrowException() {
        // Arrange
        when(userRepository.findByUsername(adminRequest.username())).thenReturn(Optional.of(adminUser));
        
        // Act & Assert
        assertThrows(DuplicateResourceException.class, 
            () -> adminService.registerAdmin(adminRequest, validSecretKey));
        verify(userRepository, never()).save(any());
    }
}
