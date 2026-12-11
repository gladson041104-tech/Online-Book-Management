
package com.example.librarymanagement.mapper;

import org.springframework.stereotype.Component;

import com.example.librarymanagement.dto.LoanResponseDTO;
import com.example.librarymanagement.entity.Loan;

@Component
public class LoanMapper {

    public LoanResponseDTO toDTO(Loan loan) {

        LoanResponseDTO dto = new LoanResponseDTO();

        dto.setId(loan.getId());
        dto.setBookId(loan.getBook().getId());
        dto.setBookTitle(loan.getBook().getTitle());
        dto.setMemberId(loan.getMember().getId());
        dto.setMemberName(loan.getMember().getName());
        dto.setIssueDate(loan.getIssueDate());
        dto.setDueDate(loan.getDueDate());
        dto.setReturnDate(loan.getReturnDate());
        dto.setStatus(loan.getStatus());

        return dto;
    }
}
