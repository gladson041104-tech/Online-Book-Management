package com.example.librarymanagement.dto;

import jakarta.validation.constraints.*;

public class MemberRequestDTO {

    @NotBlank(message = "Name is required")
    @Size(max=150)
    private String name;

    @NotBlank
    @Email(message = "Enter a valid email")
    @Size(max=180)
    private String email;

    @Size(min = 8, max = 72, message = "Use 8 to 72 characters")
    private String password;

    @Size(max=30)
    private String phone;
    @Size(max=255)
    private String address;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
