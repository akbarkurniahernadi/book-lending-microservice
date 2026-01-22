package com.demandlane.booklending.repository;

import com.demandlane.booklending.model.entity.Loan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByMemberIdAndReturnedAtIsNull(Long memberId);
    
    @Query("SELECT COUNT(l) FROM Loan l WHERE l.memberId = :memberId AND l.returnedAt IS NULL")
    long countActiveLoansByMemberId(Long memberId);
    
    @Query("SELECT CASE WHEN COUNT(l) > 0 THEN true ELSE false END FROM Loan l " +
           "WHERE l.memberId = :memberId AND l.returnedAt IS NULL AND l.dueDate < :now")
    boolean hasOverdueLoans(Long memberId, LocalDateTime now);
    
    List<Loan> findByBookIdAndReturnedAtIsNull(Long bookId);
    
    // Query optimization with JOIN FETCH to avoid N+1 problem
    @Query("SELECT l FROM Loan l " +
           "LEFT JOIN FETCH l.book " +
           "LEFT JOIN FETCH l.member")
    Page<Loan> findAllWithDetails(Pageable pageable);
    
    @Query("SELECT l FROM Loan l " +
           "LEFT JOIN FETCH l.book " +
           "LEFT JOIN FETCH l.member " +
           "WHERE l.memberId = :memberId AND l.returnedAt IS NULL")
    List<Loan> findActiveLoansByMemberWithDetails(Long memberId);
}
