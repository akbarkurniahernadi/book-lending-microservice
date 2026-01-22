package com.demandlane.booklending.service;

import com.demandlane.booklending.exception.BusinessException;
import com.demandlane.booklending.exception.DuplicateResourceException;
import com.demandlane.booklending.exception.ResourceNotFoundException;
import com.demandlane.booklending.mapper.MemberMapper;
import com.demandlane.booklending.model.dto.MemberDto;
import com.demandlane.booklending.model.entity.Member;
import com.demandlane.booklending.model.entity.User;
import com.demandlane.booklending.model.response.MemberResponse;
import com.demandlane.booklending.repository.MemberRepository;
import com.demandlane.booklending.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {
    
    @Mock
    private MemberRepository memberRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private MemberMapper memberMapper;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @InjectMocks
    private MemberService memberService;
    
    private Member member;
    private User user;
    private MemberDto memberDto;
    private MemberResponse memberResponse;
    
    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .username("john_doe")
                .password("encoded_password")
                .role(User.Role.MEMBER)
                .build();
        
        member = Member.builder()
                .id(1L)
                .name("John Doe")
                .email("john@example.com")
                .user(user)
                .build();
        
        memberDto = new MemberDto(
                null,
                "John Doe",
                "john@example.com",
                "john_doe",
                "password123",
                null
        );
        
        memberResponse = new MemberResponse(
                1L,
                "John Doe",
                "john@example.com",
                1L,
                "john_doe"
        );
    }
    
    @Test
    void getAllMembers_ShouldReturnPageOfMembers() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Member> memberPage = new PageImpl<>(Arrays.asList(member));
        when(memberRepository.findAllWithUser(pageable)).thenReturn(memberPage);
        when(memberMapper.toResponse(any(Member.class))).thenReturn(memberResponse);
        
        // Act
        Page<MemberResponse> result = memberService.getAllMembers(pageable);
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(memberRepository).findAllWithUser(pageable);
    }
    
    @Test
    void getMemberById_WhenMemberExists_ShouldReturnMember() {
        // Arrange
        when(memberRepository.findByIdWithUser(1L)).thenReturn(Optional.of(member));
        when(memberMapper.toResponse(member)).thenReturn(memberResponse);
        
        // Act
        MemberResponse result = memberService.getMemberById(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.name());
        verify(memberRepository).findByIdWithUser(1L);
    }
    
    @Test
    void getMemberById_WhenMemberNotFound_ShouldThrowException() {
        // Arrange
        when(memberRepository.findByIdWithUser(1L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> memberService.getMemberById(1L));
        verify(memberRepository).findByIdWithUser(1L);
    }
    
    @Test
    void createMember_WhenValidData_ShouldCreateMemberAndUser() {
        // Arrange
        when(memberRepository.existsByEmail(memberDto.email())).thenReturn(false);
        when(userRepository.findByUsername(memberDto.username())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(memberDto.password())).thenReturn("encoded_password");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(memberRepository.save(any(Member.class))).thenReturn(member);
        when(memberMapper.toResponse(member)).thenReturn(memberResponse);
        
        // Act
        MemberResponse result = memberService.createMember(memberDto);
        
        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.name());
        verify(memberRepository).existsByEmail(memberDto.email());
        verify(userRepository).findByUsername(memberDto.username());
        verify(passwordEncoder).encode(memberDto.password());
        verify(userRepository).save(any(User.class));
        verify(memberRepository).save(any(Member.class));
    }
    
    @Test
    void createMember_WhenEmailExists_ShouldThrowException() {
        // Arrange
        when(memberRepository.existsByEmail(memberDto.email())).thenReturn(true);
        
        // Act & Assert
        assertThrows(DuplicateResourceException.class, () -> memberService.createMember(memberDto));
        verify(memberRepository).existsByEmail(memberDto.email());
        verify(userRepository, never()).save(any());
        verify(memberRepository, never()).save(any());
    }
    
    @Test
    void createMember_WhenUsernameExists_ShouldThrowException() {
        // Arrange
        when(memberRepository.existsByEmail(memberDto.email())).thenReturn(false);
        when(userRepository.findByUsername(memberDto.username())).thenReturn(Optional.of(user));
        
        // Act & Assert
        assertThrows(DuplicateResourceException.class, () -> memberService.createMember(memberDto));
        verify(memberRepository).existsByEmail(memberDto.email());
        verify(userRepository).findByUsername(memberDto.username());
        verify(userRepository, never()).save(any());
        verify(memberRepository, never()).save(any());
    }
    
    @Test
    void updateMember_WhenValidData_ShouldUpdateMember() {
        // Arrange
        MemberDto updateDto = new MemberDto(
                1L,
                "John Updated",
                "john@example.com",
                "john_doe",
                "password123",
                null
        );
        
        Member updatedMember = Member.builder()
                .id(1L)
                .name("John Updated")
                .email("john@example.com")
                .user(user)
                .build();
        
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(memberRepository.save(any(Member.class))).thenReturn(updatedMember);
        when(memberMapper.toResponse(updatedMember)).thenReturn(
                new MemberResponse(1L, "John Updated", "john@example.com", 1L, "john_doe")
        );
        
        // Act
        MemberResponse result = memberService.updateMember(1L, updateDto);
        
        // Assert
        assertNotNull(result);
        assertEquals("John Updated", result.name());
        verify(memberRepository).findById(1L);
        verify(memberRepository).save(any(Member.class));
    }
    
    @Test
    void updateMember_WhenMemberNotFound_ShouldThrowException() {
        // Arrange
        when(memberRepository.findById(1L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> memberService.updateMember(1L, memberDto));
        verify(memberRepository).findById(1L);
        verify(memberRepository, never()).save(any());
    }
    
    @Test
    void updateMember_WhenEmailAlreadyExists_ShouldThrowException() {
        // Arrange
        MemberDto updateDto = new MemberDto(
                1L,
                "John Doe",
                "newemail@example.com",
                "john_doe",
                "password123",
                null
        );
        
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(memberRepository.existsByEmail("newemail@example.com")).thenReturn(true);
        
        // Act & Assert
        assertThrows(BusinessException.class, () -> memberService.updateMember(1L, updateDto));
        verify(memberRepository).findById(1L);
        verify(memberRepository).existsByEmail("newemail@example.com");
        verify(memberRepository, never()).save(any());
    }
    
    @Test
    void deleteMember_WhenMemberExists_ShouldDeleteMember() {
        // Arrange
        when(memberRepository.existsById(1L)).thenReturn(true);
        
        // Act
        memberService.deleteMember(1L);
        
        // Assert
        verify(memberRepository).existsById(1L);
        verify(memberRepository).deleteById(1L);
    }
    
    @Test
    void deleteMember_WhenMemberNotFound_ShouldThrowException() {
        // Arrange
        when(memberRepository.existsById(1L)).thenReturn(false);
        
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> memberService.deleteMember(1L));
        verify(memberRepository).existsById(1L);
        verify(memberRepository, never()).deleteById(any());
    }
}
