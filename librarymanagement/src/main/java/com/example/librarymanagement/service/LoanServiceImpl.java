
package com.example.librarymanagement.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.librarymanagement.dto.*;
import com.example.librarymanagement.entity.*;
import com.example.librarymanagement.exception.ResourceNotFoundException;
import com.example.librarymanagement.mapper.LoanMapper;
import com.example.librarymanagement.repository.*;

@Service
@Transactional
public class LoanServiceImpl implements LoanService {

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;
    private final LoanMapper loanMapper;

    public LoanServiceImpl(
            BookRepository bookRepository,
            MemberRepository memberRepository,
            LoanRepository loanRepository,
            LoanMapper loanMapper) {

        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
        this.loanMapper = loanMapper;
    }

    @Override
    public LoanResponseDTO issueBook(LoanRequestDTO dto) {

        Book book = bookRepository.findById(dto.getBookId())
            .orElseThrow(() ->
                new ResourceNotFoundException("Book not found")
            );

        Member member = memberRepository.findById(dto.getMemberId())
            .orElseThrow(() ->
                new ResourceNotFoundException("Member not found")
            );

        if (book.getAvailableCopies() <= 0) {
            throw new IllegalArgumentException(
                "Book is not available"
            );
        }

        book.setAvailableCopies(
            book.getAvailableCopies() - 1
        );

        bookRepository.save(book);

        Loan loan = new Loan();

        loan.setBook(book);
        loan.setMember(member);
        loan.setIssueDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(14));
        loan.setStatus("ISSUED");

        return loanMapper.toDTO(loanRepository.save(loan));
    }

    @Override
    public LoanResponseDTO returnBook(Long loanId) {

        Loan loan = loanRepository.findById(loanId)
            .orElseThrow(() ->
                new ResourceNotFoundException("Loan not found")
            );

        if ("RETURNED".equals(loan.getStatus())) {
            throw new IllegalArgumentException(
                "Book already returned"
            );
        }

        Book book = loan.getBook();

        book.setAvailableCopies(
            book.getAvailableCopies() + 1
        );

        bookRepository.save(book);

        loan.setReturnDate(LocalDate.now());
        loan.setStatus("RETURNED");

        return loanMapper.toDTO(loanRepository.save(loan));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponseDTO> getAllLoans() {

        return loanRepository.findAll()
            .stream()
            .map(loanMapper::toDTO)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponseDTO> getLoansByMember(Long memberId) {

        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found");
        }

        return loanRepository.findByMemberId(memberId)
            .stream()
            .map(loanMapper::toDTO)
            .toList();
    }
}
