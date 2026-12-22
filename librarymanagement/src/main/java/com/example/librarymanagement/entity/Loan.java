package com.example.librarymanagement.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    private LocalDate issueDate;

    private LocalDate dueDate;

    private LocalDate returnDate;

    private String status;

    @Column(precision = 7, scale = 2)
    private BigDecimal dailyFine;
    private Boolean finePaid;

    public void setDailyFine(BigDecimal value) { dailyFine = value; }
    public void setFinePaid(boolean value) { finePaid = value; }
    public boolean isFinePaid() { return Boolean.TRUE.equals(finePaid); }

    public long overdueDays(LocalDate today) {
        if (dueDate == null) return 0;
        return Math.max(0, ChronoUnit.DAYS.between(
                dueDate, returnDate == null ? today : returnDate));
    }

    public BigDecimal fine(LocalDate today) {
        if (dailyFine == null) return BigDecimal.ZERO;
        return dailyFine.multiply(BigDecimal.valueOf(overdueDays(today)));
    }

    public Loan() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
