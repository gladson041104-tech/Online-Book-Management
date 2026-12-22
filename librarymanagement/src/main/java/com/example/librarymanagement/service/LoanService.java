package com.example.librarymanagement.service;

import java.util.List;

import com.example.librarymanagement.dto.LoanRequestDTO;
import com.example.librarymanagement.dto.LoanResponseDTO;

public interface LoanService {

    LoanResponseDTO issueBook(LoanRequestDTO dto);

    LoanResponseDTO settleFine(Long loanId);

    LoanResponseDTO returnBook(Long loanId);

    List<LoanResponseDTO> getAllLoans();

    List<LoanResponseDTO> getLoansByMember(Long memberId);
}
