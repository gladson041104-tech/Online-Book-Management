package com.example.librarymanagement.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.librarymanagement.dto.*;
import com.example.librarymanagement.entity.Member;
import com.example.librarymanagement.exception.ResourceNotFoundException;
import com.example.librarymanagement.mapper.MemberMapper;
import com.example.librarymanagement.repository.MemberRepository;

@Service
@Transactional
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;
    private final MemberMapper memberMapper;

    public MemberServiceImpl(
            MemberRepository memberRepository,
            MemberMapper memberMapper) {
        this.memberRepository = memberRepository;
        this.memberMapper = memberMapper;
    }

    @Override
    public MemberResponseDTO addMember(MemberRequestDTO dto) {

        if (memberRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException(
                "Email already registered"
            );
        }

        Member member = memberMapper.toEntity(dto);

        return memberMapper.toDTO(memberRepository.save(member));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MemberResponseDTO> getAllMembers() {

        return memberRepository.findAll()
            .stream()
            .map(memberMapper::toDTO)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MemberResponseDTO getMemberById(Long id) {

        Member member = memberRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Member not found: " + id)
            );

        return memberMapper.toDTO(member);
    }

    @Override
    public MemberResponseDTO updateMember(
            Long id, MemberRequestDTO dto) {

        Member member = memberRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Member not found: " + id)
            );

        memberRepository.findByEmail(dto.getEmail())
            .filter(existing -> !existing.getId().equals(id))
            .ifPresent(existing -> {
                throw new IllegalArgumentException(
                    "Email already registered"
                );
            });

        memberMapper.updateEntity(member, dto);

        return memberMapper.toDTO(memberRepository.save(member));
    }

    @Override
    public void deleteMember(Long id) {

        Member member = memberRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Member not found: " + id)
            );

        memberRepository.delete(member);
    }
}
