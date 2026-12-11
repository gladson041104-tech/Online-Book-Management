
package com.example.librarymanagement.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.example.librarymanagement.dto.*;
import com.example.librarymanagement.service.MemberService;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping
    public ResponseEntity<MemberResponseDTO> addMember(
            @Valid @RequestBody MemberRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(memberService.addMember(dto));
    }

    @GetMapping
    public ResponseEntity<List<MemberResponseDTO>> getAllMembers() {

        return ResponseEntity.ok(memberService.getAllMembers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MemberResponseDTO> getMemberById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            memberService.getMemberById(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<MemberResponseDTO> updateMember(
            @PathVariable Long id,
            @Valid @RequestBody MemberRequestDTO dto) {

        return ResponseEntity.ok(
            memberService.updateMember(id, dto)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMember(
            @PathVariable Long id) {

        memberService.deleteMember(id);

        return ResponseEntity.ok("Member deleted successfully");
    }
}

