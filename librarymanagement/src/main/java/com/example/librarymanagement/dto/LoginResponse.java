package com.example.librarymanagement.dto;

public record LoginResponse(String token, String message, String email, String role, String name) {}
