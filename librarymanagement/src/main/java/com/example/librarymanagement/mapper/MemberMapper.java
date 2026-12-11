
package com.example.librarymanagement.mapper;

import org.springframework.stereotype.Component;

import com.example.librarymanagement.dto.MemberRequestDTO;
import com.example.librarymanagement.dto.MemberResponseDTO;
import com.example.librarymanagement.entity.Member;

@Component
public class MemberMapper {

    public Member toEntity(MemberRequestDTO dto) {

        Member member = new Member();

        member.setName(dto.getName());
        member.setEmail(dto.getEmail());
        member.setPhone(dto.getPhone());
        member.setAddress(dto.getAddress());

        return member;
    }

    public MemberResponseDTO toDTO(Member member) {

        MemberResponseDTO dto = new MemberResponseDTO();

        dto.setId(member.getId());
        dto.setName(member.getName());
        dto.setEmail(member.getEmail());
        dto.setPhone(member.getPhone());
        dto.setAddress(member.getAddress());

        return dto;
    }

    public void updateEntity(Member member, MemberRequestDTO dto) {

        member.setName(dto.getName());
        member.setEmail(dto.getEmail());
        member.setPhone(dto.getPhone());
        member.setAddress(dto.getAddress());
    }
}
