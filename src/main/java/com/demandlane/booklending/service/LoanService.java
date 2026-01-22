package com.demandlane.booklending.service;

import com.demandlane.booklending.config.LendingConfig;
import com.demandlane.booklending.mapper.LoanMapper;
import com.demandlane.booklending.model.dto.LoanDto;
import com.demandlane.booklending.model.entity.Book;
import com.demandlane.booklending.model.entity.Loan;
import com.demandlane.booklending.model.entity.Member;
import com.demandlane.booklending.model.request.BorrowRequest;
import com.demandlane.booklending.model.response.LoanResponse;
import com.demandlane.booklending.exception.BusinessException;
import com.demandlane.booklending.exception.ResourceNotFoundException;
import com.demandlane.booklending.repository.BookRepository;
import com.demandlane.booklending.repository.LoanRepository;
import com.demandlane.booklending.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanService {
    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final LendingConfig lendingConfig;
    private final LoanMapper loanMapper;
    
    @Transactional(readOnly = true)
    public Page<LoanResponse> getAllLoans(Pageable pageable) {
        log.info("Fetching all loans with pagination - page: {}, size: {}", 
                 pageable.getPageNumber(), pageable.getPageSize());
        return loanRepository.findAllWithDetails(pageable)
                .map(loanMapper::toResponse);
    }
    
    @Transactional(readOnly = true)
    public LoanResponse getLoanById(Long id) {
        log.info("Fetching loan with id: {}", id);
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found with id: " + id));
        return loanMapper.toResponse(loan);
    }
    
    @Transactional(readOnly = true)
    public List<LoanResponse> getActiveLoansByMember(Long memberId) {
        log.info("Fetching active loans for member: {}", memberId);
        return loanRepository.findActiveLoansByMemberWithDetails(memberId).stream()
                .map(loanMapper::toResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public LoanResponse borrowBook(BorrowRequest request) {
        log.info("Processing borrow request for book: {} by member: {}", request.bookId(), request.memberId());
        
        // Validate member exists
        Member member = memberRepository.findById(request.memberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + request.memberId()));
        
        // Validate book exists
        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + request.bookId()));
        
        // Rule 1: Check maximum active loans
        long activeLoans = loanRepository.countActiveLoansByMemberId(request.memberId());
        if (activeLoans >= lendingConfig.getMaxActiveLoans()) {
            throw new BusinessException(
                    String.format("Member has reached maximum active loans limit (%d)", lendingConfig.getMaxActiveLoans())
            );
        }
        
        // Rule 2: Check for overdue loans
        if (!lendingConfig.isAllowBorrowWithOverdue()) {
            boolean hasOverdue = loanRepository.hasOverdueLoans(request.memberId(), LocalDateTime.now());
            if (hasOverdue) {
                throw new BusinessException("Member has overdue loans and cannot borrow new books");
            }
        }
        
        // Check book availability
        if (book.getAvailableCopies() <= 0) {
            throw new BusinessException("Book is not available for borrowing");
        }
        
        // Create loan using builder
        Loan loan = Loan.builder()
                .bookId(request.bookId())
                .memberId(request.memberId())
                .borrowedAt(LocalDateTime.now())
                .dueDate(LocalDateTime.now().plusDays(lendingConfig.getLoanDurationDays()))
                .build();
        
        // Update book availability
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);
        
        Loan savedLoan = loanRepository.save(loan);
        log.info("Book borrowed successfully. Loan id: {}", savedLoan.getId());
        
        return loanMapper.toResponse(savedLoan);
    }
    
    @Transactional
    public LoanResponse returnBook(Long loanId) {
        log.info("Processing return for loan: {}", loanId);
        
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found with id: " + loanId));
        
        if (loan.getReturnedAt() != null) {
            throw new BusinessException("Book has already been returned");
        }
        
        // Mark as returned
        loan.setReturnedAt(LocalDateTime.now());
        
        // Update book availability
        Book book = bookRepository.findById(loan.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + loan.getBookId()));
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);
        
        Loan updatedLoan = loanRepository.save(loan);
        log.info("Book returned successfully. Loan id: {}", updatedLoan.getId());
        
        return loanMapper.toResponse(updatedLoan);
    }
}
