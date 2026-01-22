package com.demandlane.booklending.controller;

import com.demandlane.booklending.model.request.BorrowRequest;
import com.demandlane.booklending.model.response.LoanResponse;
import com.demandlane.booklending.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
@Tag(name = "Loans", description = "Loan management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class LoanController {
    private final LoanService loanService;
    
    @GetMapping
    @Operation(summary = "Get all loans", description = "Retrieve all loan records with pagination")
    public ResponseEntity<Page<LoanResponse>> getAllLoans(Pageable pageable) {
        return ResponseEntity.ok(loanService.getAllLoans(pageable));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get loan by ID", description = "Retrieve a specific loan by its ID")
    public ResponseEntity<LoanResponse> getLoanById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.getLoanById(id));
    }
    
    @GetMapping("/member/{memberId}")
    @Operation(summary = "Get active loans by member", description = "Retrieve all active loans for a specific member")
    public ResponseEntity<List<LoanResponse>> getActiveLoansByMember(@PathVariable Long memberId) {
        return ResponseEntity.ok(loanService.getActiveLoansByMember(memberId));
    }
    
    @PostMapping("/borrow")
    @Operation(summary = "Borrow a book", description = "Create a new loan for a member to borrow a book")
    public ResponseEntity<LoanResponse> borrowBook(@Valid @RequestBody BorrowRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(loanService.borrowBook(request));
    }
    
    @PutMapping("/{id}/return")
    @Operation(summary = "Return a book", description = "Mark a loan as returned")
    public ResponseEntity<LoanResponse> returnBook(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.returnBook(id));
    }
}
