package com.demandlane.booklending.service;

import com.demandlane.booklending.config.LendingConfig;
import com.demandlane.booklending.mapper.LoanMapper;
import com.demandlane.booklending.model.entity.Book;
import com.demandlane.booklending.model.entity.Loan;
import com.demandlane.booklending.model.entity.Member;
import com.demandlane.booklending.model.request.BorrowRequest;
import com.demandlane.booklending.model.response.LoanResponse;
import com.demandlane.booklending.exception.BusinessException;
import com.demandlane.booklending.repository.BookRepository;
import com.demandlane.booklending.repository.LoanRepository;
import com.demandlane.booklending.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {
    
    @Mock
    private LoanRepository loanRepository;
    
    @Mock
    private BookRepository bookRepository;
    
    @Mock
    private MemberRepository memberRepository;
    
    @Mock
    private LendingConfig lendingConfig;
    
    @Mock
    private LoanMapper loanMapper;
    
    @InjectMocks
    private LoanService loanService;
    
    private Book testBook;
    private Member testMember;
    private Loan testLoan;
    private LoanResponse testLoanResponse;
    
    @BeforeEach
    void setUp() {
        testBook = Book.builder()
                .id(1L)
                .title("Test Book")
                .author("Test Author")
                .isbn("123456")
                .totalCopies(5)
                .availableCopies(5)
                .build();
                
        testMember = Member.builder()
                .id(1L)
                .name("Test Member")
                .email("test@example.com")
                .build();
                
        testLoan = Loan.builder()
                .id(1L)
                .bookId(1L)
                .memberId(1L)
                .borrowedAt(LocalDateTime.now())
                .dueDate(LocalDateTime.now().plusDays(14))
                .build();
                
        testLoanResponse = new LoanResponse(1L, 1L, 1L, 
                LocalDateTime.now(), LocalDateTime.now().plusDays(14), null);
        
        when(lendingConfig.getMaxActiveLoans()).thenReturn(3);
        when(lendingConfig.getLoanDurationDays()).thenReturn(14);
        when(lendingConfig.isAllowBorrowWithOverdue()).thenReturn(false);
    }
    
    @Test
    void borrowBook_Success() {
        BorrowRequest request = new BorrowRequest(1L, 1L);
        
        when(memberRepository.findById(1L)).thenReturn(Optional.of(testMember));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(loanRepository.countActiveLoansByMemberId(1L)).thenReturn(0L);
        when(loanRepository.hasOverdueLoans(eq(1L), any(LocalDateTime.class))).thenReturn(false);
        when(loanRepository.save(any(Loan.class))).thenReturn(testLoan);
        when(loanMapper.toResponse(any(Loan.class))).thenReturn(testLoanResponse);
        
        LoanResponse result = loanService.borrowBook(request);
        
        assertNotNull(result);
        assertEquals(1L, result.bookId());
        assertEquals(1L, result.memberId());
        verify(bookRepository).save(any(Book.class));
        verify(loanRepository).save(any(Loan.class));
    }
    
    @Test
    void borrowBook_ExceedsMaxLoans() {
        BorrowRequest request = new BorrowRequest(1L, 1L);
        
        when(memberRepository.findById(1L)).thenReturn(Optional.of(testMember));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(loanRepository.countActiveLoansByMemberId(1L)).thenReturn(3L);
        
        assertThrows(BusinessException.class, () -> loanService.borrowBook(request));
    }
    
    @Test
    void borrowBook_HasOverdueLoans() {
        BorrowRequest request = new BorrowRequest(1L, 1L);
        
        when(memberRepository.findById(1L)).thenReturn(Optional.of(testMember));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(loanRepository.countActiveLoansByMemberId(1L)).thenReturn(0L);
        when(loanRepository.hasOverdueLoans(eq(1L), any(LocalDateTime.class))).thenReturn(true);
        
        assertThrows(BusinessException.class, () -> loanService.borrowBook(request));
    }
    
    @Test
    void borrowBook_BookNotAvailable() {
        BorrowRequest request = new BorrowRequest(1L, 1L);
        testBook.setAvailableCopies(0);
        
        when(memberRepository.findById(1L)).thenReturn(Optional.of(testMember));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(loanRepository.countActiveLoansByMemberId(1L)).thenReturn(0L);
        when(loanRepository.hasOverdueLoans(eq(1L), any(LocalDateTime.class))).thenReturn(false);
        
        assertThrows(BusinessException.class, () -> loanService.borrowBook(request));
    }
}
