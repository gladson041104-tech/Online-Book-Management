package com.example.librarymanagement.controller;

import com.example.librarymanagement.entity.LibrarySettings;
import com.example.librarymanagement.repository.SettingsRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {
    private final SettingsRepository settings;

    public SettingsController(SettingsRepository settings) { this.settings = settings; }

    @GetMapping
    public LibrarySettings read() { return settings.current(); }

    @PutMapping
    public LibrarySettings save(@Valid @RequestBody LibrarySettings request) {
        LibrarySettings current = settings.current();
        current.setName(request.getName());
        current.setContactEmail(request.getContactEmail());
        current.setLoanDays(request.getLoanDays());
        current.setDailyFine(request.getDailyFine());
        return settings.save(current);
    }
}
