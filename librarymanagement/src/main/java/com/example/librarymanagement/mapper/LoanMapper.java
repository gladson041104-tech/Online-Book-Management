package com.example.librarymanagement.mapper;

import com.example.librarymanagement.dto.LoanResponseDTO;
import com.example.librarymanagement.entity.Loan;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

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
        var today = LocalDate.now();
        dto.setOverdueDays(loan.overdueDays(today));
        dto.setFine(loan.fine(today));
        dto.setFinePaid(loan.isFinePaid());

        return dto;
    }
}
