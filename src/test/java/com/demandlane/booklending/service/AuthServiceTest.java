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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("member1")
                .password("encodedPassword")
                .role(User.Role.MEMBER)
                .build();
                
        userDetails = org.springframework.security.core.userdetails.User
                .withUsername("member1")
                .password("encodedPassword")
                .roles("MEMBER")
                .build();
    }

    @Test
    void login_Success() {
        LoginRequest request = new LoginRequest("member1", "password");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);
        when(userDetailsService.loadUserByUsername("member1")).thenReturn(userDetails);
        when(jwtUtil.generateToken(userDetails)).thenReturn("token123");
        when(userRepository.findByUsername("member1")).thenReturn(Optional.of(testUser));

        LoginResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("token123", response.token());
        assertEquals("member1", response.username());
        assertEquals("MEMBER", response.role());

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository).findByUsername("member1");
    }

    @Test
    void login_UserNotFound() {
        LoginRequest request = new LoginRequest("unknown", "password");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);
        when(userDetailsService.loadUserByUsername("unknown")).thenReturn(userDetails);
        when(jwtUtil.generateToken(userDetails)).thenReturn("token123");
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> authService.login(request));
    }

    @Test
    void register_AsMember_Success() {
        RegisterRequest request = new RegisterRequest(
                "john", "password123", "John Doe", "john@example.com"
        );
        User savedUser = User.builder()
                .id(1L)
                .username("john")
                .password("encodedPassword")
                .role(User.Role.MEMBER)
                .build();

        when(userRepository.findByUsername("john")).thenReturn(Optional.empty());
        when(memberRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(memberRepository.save(any(Member.class))).thenReturn(new Member());
        when(userDetailsService.loadUserByUsername("john")).thenReturn(userDetails);
        when(jwtUtil.generateToken(userDetails)).thenReturn("token123");

        LoginResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("token123", response.token());
        assertEquals("john", response.username());
        assertEquals("MEMBER", response.role());

        verify(userRepository).save(any(User.class));
        verify(memberRepository).save(any(Member.class));
    }

    @Test
    void register_UsernameAlreadyExists() {
        RegisterRequest request = new RegisterRequest(
                "john", "password123", "John Doe", "john@example.com"
        );

        when(userRepository.findByUsername("john")).thenReturn(Optional.of(testUser));

        assertThrows(DuplicateResourceException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void register_EmailAlreadyExists() {
        RegisterRequest request = new RegisterRequest(
                "john", "password123", "John Doe", "john@example.com"
        );

        when(userRepository.findByUsername("john")).thenReturn(Optional.empty());
        when(memberRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void register_MemberWithoutName_ThrowsException() {
        RegisterRequest request = new RegisterRequest(
                "john", "password123", null, "john@example.com"
        );

        when(userRepository.findByUsername("john")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> authService.register(request));
    }

    @Test
    void register_MemberWithoutEmail_ThrowsException() {
        RegisterRequest request = new RegisterRequest(
                "john", "password123", "John Doe", null
        );

        when(userRepository.findByUsername("john")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> authService.register(request));
    }
}
