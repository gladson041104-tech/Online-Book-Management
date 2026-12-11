
package com.example.librarymanagement.service;

import java.util.List;

import com.example.librarymanagement.dto.MemberRequestDTO;
import com.example.librarymanagement.dto.MemberResponseDTO;

public interface MemberService {

    MemberResponseDTO addMember(MemberRequestDTO dto);

    List<MemberResponseDTO> getAllMembers();

    MemberResponseDTO getMemberById(Long id);

    MemberResponseDTO updateMember(Long id, MemberRequestDTO dto);

    void deleteMember(Long id);
}
