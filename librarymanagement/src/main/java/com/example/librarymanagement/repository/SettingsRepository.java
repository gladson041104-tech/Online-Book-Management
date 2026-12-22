package com.example.librarymanagement.repository;

import com.example.librarymanagement.entity.LibrarySettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SettingsRepository extends JpaRepository<LibrarySettings, Long> {
    default LibrarySettings current() {
        return findById(1L).orElseGet(LibrarySettings::new);
    }
}
