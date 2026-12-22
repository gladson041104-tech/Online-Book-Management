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
    private final SettingsRepository settings;

    public LoanServiceImpl(
            BookRepository bookRepository,
            MemberRepository memberRepository,
            LoanRepository loanRepository,
            LoanMapper loanMapper, SettingsRepository settings) {
        this.settings = settings;

        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
        this.loanMapper = loanMapper;
    }

    @Override
    public LoanResponseDTO issueBook(LoanRequestDTO dto) {

        Book book = bookRepository.lockById(dto.getBookId())
            .orElseThrow(() ->
                new ResourceNotFoundException("Book not found")
            );

        Member member = memberRepository.findById(dto.getMemberId())
            .orElseThrow(() ->
                new ResourceNotFoundException("Member not found")
            );

        if (!"ROLE_USER".equals(member.getRole())) {
            throw new IllegalArgumentException("Choose a registered borrower");
        }
        if (book.getAvailableCopies() == null || book.getAvailableCopies() <= 0) {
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
        LibrarySettings policy = settings.current();
        loan.setIssueDate(LocalDate.now());
        loan.setDueDate(loan.getIssueDate().plusDays(policy.getLoanDays()));
        loan.setDailyFine(policy.getDailyFine());
        loan.setStatus("ISSUED");

        return loanMapper.toDTO(loanRepository.save(loan));
    }

    @Override
    public LoanResponseDTO returnBook(Long loanId) {

        Loan loan = loanRepository.lockById(loanId)
            .orElseThrow(() ->
                new ResourceNotFoundException("Loan not found")
            );

        if ("RETURNED".equals(loan.getStatus())) {
            throw new IllegalArgumentException(
                "Book already returned"
            );
        }

        Book book = bookRepository.lockById(loan.getBook().getId()).orElseThrow();
        if (book.getAvailableCopies() >= book.getTotalCopies()) {
            throw new IllegalArgumentException("Inventory mismatch. Check this book before returning.");
        }

        book.setAvailableCopies(
            book.getAvailableCopies() + 1
        );

        bookRepository.save(book);

        loan.setReturnDate(LocalDate.now());
        loan.setStatus("RETURNED");

        return loanMapper.toDTO(loanRepository.save(loan));
    }

    @Override
    public LoanResponseDTO settleFine(Long loanId) {
        Loan loan = loanRepository.lockById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
        if (!"RETURNED".equals(loan.getStatus()) || loan.fine(LocalDate.now()).signum() <= 0) {
            throw new IllegalArgumentException("Only a returned loan with an outstanding fine can be settled.");
        }
        if (loan.isFinePaid()) throw new IllegalArgumentException("This fine was already recorded as paid.");
        loan.setFinePaid(true);
        return loanMapper.toDTO(loan);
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
