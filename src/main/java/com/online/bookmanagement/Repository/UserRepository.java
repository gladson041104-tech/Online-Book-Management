package com.online.bookmanagement.Repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.online.bookmanagement.entity.User;

import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
}

