package com.example.librarymanagement.repository;

import com.example.librarymanagement.entity.Loan;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Loan e where e.id = :id")
    Optional<Loan> lockById(@Param("id") Long id);

    @Override
    @EntityGraph(attributePaths = {"member", "book"})
    List<Loan> findAll();

    @EntityGraph(attributePaths = {"member", "book"})
    List<Loan> findByMemberId(Long memberId);

    List<Loan> findByBookId(Long bookId);

    List<Loan> findByStatus(String status);

    long countByStatusIgnoreCase(String status);

    long countByStatusIgnoreCaseAndDueDateBefore(
            String status, LocalDate date);
}
