package com.demandlane.booklending.repository;

import com.demandlane.booklending.model.entity.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByEmail(String email);
    boolean existsByEmail(String email);
    
    // N+1 Query Solution: Eager fetch with JOIN FETCH
    @Query("SELECT m FROM Member m JOIN FETCH m.user")
    Page<Member> findAllWithUser(Pageable pageable);
    
    @Query("SELECT m FROM Member m JOIN FETCH m.user WHERE m.id = :id")
    Optional<Member> findByIdWithUser(@Param("id") Long id);
}
