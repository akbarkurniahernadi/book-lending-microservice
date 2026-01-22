package com.demandlane.booklending.controller;

import com.demandlane.booklending.model.dto.MemberDto;
import com.demandlane.booklending.model.response.MemberResponse;
import com.demandlane.booklending.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
@Tag(name = "Members", description = "Member management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class MemberController {
    private final MemberService memberService;
    
    @GetMapping
    @Operation(summary = "Get all members", description = "Retrieve all library members with pagination")
    public ResponseEntity<Page<MemberResponse>> getAllMembers(Pageable pageable) {
        return ResponseEntity.ok(memberService.getAllMembers(pageable));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get member by ID", description = "Retrieve a specific member by their ID")
    public ResponseEntity<MemberResponse> getMemberById(@PathVariable Long id) {
        return ResponseEntity.ok(memberService.getMemberById(id));
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create member", description = "Register a new library member (Admin only)")
    public ResponseEntity<MemberResponse> createMember(@Valid @RequestBody MemberDto memberDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.createMember(memberDto));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update member", description = "Update an existing member (Admin only)")
    public ResponseEntity<MemberResponse> updateMember(@PathVariable Long id, @Valid @RequestBody MemberDto memberDto) {
        return ResponseEntity.ok(memberService.updateMember(id, memberDto));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete member", description = "Remove a member from the library (Admin only)")
    public ResponseEntity<Void> deleteMember(@PathVariable Long id) {
        memberService.deleteMember(id);
        return ResponseEntity.noContent().build();
    }
}
