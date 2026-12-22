package com.example.librarymanagement.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.example.librarymanagement.dto.DashboardResponseDTO;
import com.example.librarymanagement.mapper.BookMapper;
import com.example.librarymanagement.mapper.MemberMapper;
import com.example.librarymanagement.repository.BookRepository;
import com.example.librarymanagement.repository.MemberRepository;
import com.example.librarymanagement.repository.LoanRepository;

@Service
public class DashboardService {

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;
    private final BookMapper bookMapper;
    private final MemberMapper memberMapper;

    public DashboardService(
            BookRepository bookRepository,
            MemberRepository memberRepository,
            LoanRepository loanRepository,
            BookMapper bookMapper,
            MemberMapper memberMapper) {

        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
        this.bookMapper = bookMapper;
        this.memberMapper = memberMapper;
    }

    public DashboardResponseDTO getDashboard() {

        DashboardResponseDTO dto = new DashboardResponseDTO();

        dto.setTotalBooks(bookRepository.count());
        dto.setTotalMembers(memberRepository.countByRole("ROLE_USER"));

        dto.setIssuedBooks(
                loanRepository.countByStatusIgnoreCase("ISSUED"));

        dto.setOverdueBooks(
                loanRepository.countByStatusIgnoreCaseAndDueDateBefore(
                        "ISSUED", LocalDate.now()));

        dto.setRecentBooks(
                bookRepository.findTop5ByOrderByIdDesc()
                        .stream()
                        .map(bookMapper::toDTO)
                        .toList());

        dto.setRecentMembers(
                memberRepository.findTop5ByRoleOrderByIdDesc("ROLE_USER")
                        .stream()
                        .map(memberMapper::toDTO)
                        .toList());

        return dto;
    }
}
