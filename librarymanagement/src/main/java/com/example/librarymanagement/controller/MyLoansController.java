package com.example.librarymanagement.controller;

import com.example.librarymanagement.dto.LoanResponseDTO;
import com.example.librarymanagement.repository.MemberRepository;
import com.example.librarymanagement.service.LoanService;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
public class MyLoansController {
    private final MemberRepository members;
    private final LoanService loans;

    public MyLoansController(MemberRepository members, LoanService loans) {
        this.members = members;
        this.loans = loans;
    }

    @GetMapping("/api/me/loans")
    public List<LoanResponseDTO> history(Principal principal) {
        var member = members.findByEmailIgnoreCase(principal.getName()).orElseThrow();
        return loans.getLoansByMember(member.getId());
    }
}
