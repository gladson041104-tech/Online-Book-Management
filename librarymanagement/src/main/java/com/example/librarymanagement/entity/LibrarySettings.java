package com.example.librarymanagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "library_settings")
public class LibrarySettings {
    @Id
    private Long id = 1L;

    @NotBlank @Size(max = 100)
    private String name = "LibraryPro";

    @Email @Size(max = 180)
    private String contactEmail = "";

    @Min(1) @Max(365)
    private int loanDays = 14;

    @NotNull @DecimalMin("0") @Digits(integer = 5, fraction = 2)
    @Column(precision = 7, scale = 2)
    private BigDecimal dailyFine = BigDecimal.ZERO;

    public String getName() { return name; }
    public void setName(String name) { this.name = name == null ? null : name.trim(); }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String email) { this.contactEmail = email == null ? "" : email.trim(); }
    public int getLoanDays() { return loanDays; }
    public void setLoanDays(int days) { this.loanDays = days; }
    public BigDecimal getDailyFine() { return dailyFine; }
    public void setDailyFine(BigDecimal fine) { this.dailyFine = fine; }
}
