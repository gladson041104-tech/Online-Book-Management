package com.example.librarymanagement.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.example.librarymanagement.dto.*;
import com.example.librarymanagement.service.LoanService;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    // Issue Book
    @PostMapping("/issue")
    public ResponseEntity<LoanResponseDTO> issueBook(
            @Valid @RequestBody LoanRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(loanService.issueBook(dto));
    }

    // Return Book
    @PutMapping("/return/{id}")
    public ResponseEntity<LoanResponseDTO> returnBook(
            @PathVariable Long id) {
        return ResponseEntity.ok(
            loanService.returnBook(id)
        );
    }

    @PutMapping("/{id}/fine-paid")
    public LoanResponseDTO settle(@PathVariable Long id) {
        return loanService.settleFine(id);
    }

    // Get All Loans
    @GetMapping
    public ResponseEntity<List<LoanResponseDTO>> getAllLoans() {
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    // Get Loans By Member
    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<LoanResponseDTO>> getLoansByMember(
            @PathVariable Long memberId) {
        return ResponseEntity.ok(
            loanService.getLoansByMember(memberId)
        );
    }
}
