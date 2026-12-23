package com.schoolerp.library.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "books")
public class Book {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(nullable = false, length = 30)
    private String isbn;
    @Column(nullable = false, length = 200)
    private String title;
    @Column(length = 120)
    private String author;
    @Column(name = "available_copies", nullable = false)
    private int availableCopies = 1;

    protected Book() {}

    public Book(UUID id, UUID tenantId, UUID schoolId, String isbn, String title, String author, int availableCopies) {
        this.id = id;
        this.tenantId = tenantId;
        this.schoolId = schoolId;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.availableCopies = availableCopies;
    }

    public UUID getId() { return id; }
    public UUID getSchoolId() { return schoolId; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getAvailableCopies() { return availableCopies; }
    public void decrementCopy() {
        if (availableCopies <= 0) throw new IllegalArgumentException("No copies available");
        availableCopies--;
    }
    public void incrementCopy() { availableCopies++; }
}
