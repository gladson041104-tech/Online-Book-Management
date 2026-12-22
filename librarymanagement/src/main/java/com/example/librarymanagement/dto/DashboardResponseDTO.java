package com.example.librarymanagement.dto;

import java.util.List;

public class DashboardResponseDTO {

    private long totalBooks;
    private long totalMembers;
    private long issuedBooks;
    private long overdueBooks;

    private List<BookResponseDTO> recentBooks;
    private List<MemberResponseDTO> recentMembers;

    public long getTotalBooks() {
        return totalBooks;
    }

    public void setTotalBooks(long totalBooks) {
        this.totalBooks = totalBooks;
    }

    public long getTotalMembers() {
        return totalMembers;
    }

    public void setTotalMembers(long totalMembers) {
        this.totalMembers = totalMembers;
    }

    public long getIssuedBooks() {
        return issuedBooks;
    }

    public void setIssuedBooks(long issuedBooks) {
        this.issuedBooks = issuedBooks;
    }

    public long getOverdueBooks() {
        return overdueBooks;
    }

    public void setOverdueBooks(long overdueBooks) {
        this.overdueBooks = overdueBooks;
    }

    public List<BookResponseDTO> getRecentBooks() {
        return recentBooks;
    }

    public void setRecentBooks(List<BookResponseDTO> recentBooks) {
        this.recentBooks = recentBooks;
    }

    public List<MemberResponseDTO> getRecentMembers() {
        return recentMembers;
    }

    public void setRecentMembers(List<MemberResponseDTO> recentMembers) {
        this.recentMembers = recentMembers;
    }
}
