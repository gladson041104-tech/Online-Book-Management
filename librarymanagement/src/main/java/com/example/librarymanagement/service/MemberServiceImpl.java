package com.example.librarymanagement.service;

import com.example.librarymanagement.dto.*;
import com.example.librarymanagement.entity.Member;
import com.example.librarymanagement.exception.ResourceNotFoundException;
import com.example.librarymanagement.mapper.MemberMapper;
import com.example.librarymanagement.repository.MemberRepository;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;
    private final MemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder;

    public MemberServiceImpl(
            MemberRepository memberRepository,
            MemberMapper memberMapper,
            PasswordEncoder passwordEncoder) {

        this.memberRepository = memberRepository;
        this.memberMapper = memberMapper;
        this.passwordEncoder = passwordEncoder;
    }

    private void validate(MemberRequestDTO dto, boolean creating) {
        dto.setName(dto.getName().trim());
        dto.setEmail(dto.getEmail().trim().toLowerCase(Locale.ROOT));
        String password = dto.getPassword();
        if ((creating || password != null) && (password == null || password.isBlank()
                || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72)) {
            throw new IllegalArgumentException("Use at least 8 characters and at most 72 UTF-8 bytes");
        }
    }

    private Member borrower(Long id) {
        return memberRepository.findById(id)
                .filter(m -> "ROLE_USER".equals(m.getRole()))
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + id));
    }

    @Override
    public MemberResponseDTO addMember(MemberRequestDTO dto) {

        validate(dto, true);
        if (memberRepository.findByEmailIgnoreCase(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }

        Member member = memberMapper.toEntity(dto);

        // Hash passwords before saving a member.
        member.setPassword(passwordEncoder.encode(dto.getPassword()));

        // Default role
        member.setRole("ROLE_USER");

        return memberMapper.toDTO(memberRepository.save(member));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MemberResponseDTO> getAllMembers() {
        return memberRepository.findAllByRoleOrderByIdDesc("ROLE_USER")
                .stream()
                .map(memberMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MemberResponseDTO getMemberById(Long id) {

        Member member = borrower(id);

        return memberMapper.toDTO(member);
    }

    @Override
    public MemberResponseDTO updateMember(Long id, MemberRequestDTO dto) {

        Member member = borrower(id);

        validate(dto, false);
        memberRepository.findByEmailIgnoreCase(dto.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Email already registered");
                });

        if (!member.getEmail().equals(dto.getEmail()) || dto.getPassword() != null) {
            member.endSessions();
        }
        member.setName(dto.getName());
        member.setEmail(dto.getEmail());
        member.setPhone(dto.getPhone());
        member.setAddress(dto.getAddress());

        // Change password only when a new password is supplied
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            member.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        return memberMapper.toDTO(memberRepository.save(member));
    }

    @Override
    public void deleteMember(Long id) {

        Member member = borrower(id);

        memberRepository.delete(member);
    }
}
