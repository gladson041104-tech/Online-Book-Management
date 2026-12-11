package com.online.bookmanagement.Service;

import org.springframework.stereotype.Service;

import com.online.bookmanagement.DTO.UserDTO;
import com.online.bookmanagement.Repository.UserRepository;
import com.online.bookmanagement.entity.User;

import java.util.List;

@Service
public class UserService {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public UserDTO registerUser(User user) {

        if (repository.findByEmail(user.getEmail())
                .isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        User saved = repository.save(user);

        return new UserDTO(
                saved.getId(),
                saved.getName(),
                saved.getEmail()
        );
    }

    public List<UserDTO> getAllUsers() {

        return repository.findAll()
                .stream()
                .map(user -> new UserDTO(
                        user.getId(),
                        user.getName(),
                        user.getEmail()
                ))
                .toList();
    }
}

