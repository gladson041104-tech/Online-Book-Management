package com.example.librarymanagement.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.librarymanagement.entity.Member;
import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByEmailIgnoreCase(String email);
    boolean existsByRole(String role);
    long countByRole(String role);
    List<Member> findAllByRoleOrderByIdDesc(String role);
    List<Member> findTop5ByRoleOrderByIdDesc(String role);
}
