package com.demandlane.booklending.service;

import com.demandlane.booklending.mapper.MemberMapper;
import com.demandlane.booklending.model.dto.MemberDto;
import com.demandlane.booklending.model.entity.Member;
import com.demandlane.booklending.model.entity.User;
import com.demandlane.booklending.model.response.MemberResponse;
import com.demandlane.booklending.exception.BusinessException;
import com.demandlane.booklending.exception.DuplicateResourceException;
import com.demandlane.booklending.exception.ResourceNotFoundException;
import com.demandlane.booklending.repository.MemberRepository;
import com.demandlane.booklending.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MemberService {
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;
    private final MemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder;
    
    @Transactional(readOnly = true)
    public Page<MemberResponse> getAllMembers(Pageable pageable) {
        log.info("Fetching all members with pagination - page: {}, size: {}", 
                 pageable.getPageNumber(), pageable.getPageSize());
        return memberRepository.findAllWithUser(pageable)
                .map(memberMapper::toResponse);
    }
    
    @Transactional(readOnly = true)
    public MemberResponse getMemberById(Long id) {
        log.info("Fetching member with id: {}", id);
        Member member = memberRepository.findByIdWithUser(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + id));
        return memberMapper.toResponse(member);
    }
    
    @Transactional
    public MemberResponse createMember(MemberDto memberDto) {
        log.info("Creating new member: {}", memberDto.name());
        
        // Check if email already exists
        if (memberRepository.existsByEmail(memberDto.email())) {
            throw new DuplicateResourceException("Member with email " + memberDto.email() + " already exists");
        }
        
        // Check if username already exists
        if (userRepository.findByUsername(memberDto.username()).isPresent()) {
            throw new DuplicateResourceException("Username " + memberDto.username() + " already exists");
        }
        
        // Create user first
        User user = User.builder()
                .username(memberDto.username())
                .password(passwordEncoder.encode(memberDto.password()))
                .role(User.Role.MEMBER)
                .build();
        
        User savedUser = userRepository.save(user);
        log.info("User created successfully with username: {}", savedUser.getUsername());
        
        // Create member with the user
        Member member = Member.builder()
                .name(memberDto.name())
                .email(memberDto.email())
                .user(savedUser)
                .build();
        
        Member savedMember = memberRepository.save(member);
        log.info("Member created successfully with id: {}", savedMember.getId());
        return memberMapper.toResponse(savedMember);
    }
    
    @Transactional
    public MemberResponse updateMember(Long id, MemberDto memberDto) {
        log.info("Updating member with id: {}", id);
        Member existingMember = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + id));
        
        if (!existingMember.getEmail().equals(memberDto.email()) && 
            memberRepository.existsByEmail(memberDto.email())) {
            throw new BusinessException("Member with email " + memberDto.email() + " already exists");
        }
        
        existingMember.setName(memberDto.name());
        existingMember.setEmail(memberDto.email());
        
        Member updatedMember = memberRepository.save(existingMember);
        log.info("Member updated successfully with id: {}", updatedMember.getId());
        return memberMapper.toResponse(updatedMember);
    }
    
    @Transactional
    public void deleteMember(Long id) {
        log.info("Deleting member with id: {}", id);
        if (!memberRepository.existsById(id)) {
            throw new ResourceNotFoundException("Member not found with id: " + id);
        }
        memberRepository.deleteById(id);
        log.info("Member deleted successfully with id: {}", id);
    }
}
