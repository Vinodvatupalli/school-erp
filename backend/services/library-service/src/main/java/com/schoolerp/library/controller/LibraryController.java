package com.schoolerp.library.controller;

import com.schoolerp.common.security.SchoolAccess;
import com.schoolerp.common.security.TenantContext;
import com.schoolerp.common.web.ResourceNotFoundException;
import com.schoolerp.library.domain.Book;
import com.schoolerp.library.domain.BookLoan;
import com.schoolerp.library.repository.BookLoanRepository;
import com.schoolerp.library.repository.BookRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class LibraryController {

    public record CreateBookRequest(@NotNull UUID schoolId, @NotBlank String isbn, @NotBlank String title, String author, @Positive int copies) {}
    public record IssueLoanRequest(@NotNull UUID schoolId, @NotNull UUID bookId, @NotNull UUID borrowerId, @NotNull LocalDate dueDate) {}

    private final BookRepository books;
    private final BookLoanRepository loans;
    private final SchoolAccess access;

    public LibraryController(BookRepository books, BookLoanRepository loans, SchoolAccess access) {
        this.books = books;
        this.loans = loans;
        this.access = access;
    }

    @GetMapping("/books")
    @PreAuthorize("hasAnyRole('LIBRARIAN','SCHOOL_ADMIN','TEACHER','STUDENT','PLATFORM_ADMIN')")
    @Transactional(readOnly = true)
    public List<Book> listBooks() {
        return books.findByTenantIdOrderByTitleAsc(TenantContext.require());
    }

    @PostMapping("/books")
    @PreAuthorize("hasAnyRole('LIBRARIAN','SCHOOL_ADMIN','PLATFORM_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Book addBook(@Valid @RequestBody CreateBookRequest req) {
        access.require(req.schoolId());
        return books.save(new Book(UUID.randomUUID(), TenantContext.require(), req.schoolId(), req.isbn(), req.title(), req.author(), req.copies()));
    }

    @PostMapping("/loans")
    @PreAuthorize("hasAnyRole('LIBRARIAN','SCHOOL_ADMIN','PLATFORM_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public BookLoan issueLoan(@Valid @RequestBody IssueLoanRequest req) {
        access.require(req.schoolId());
        var book = books.findById(req.bookId()).orElseThrow(() -> new ResourceNotFoundException("Book not found: " + req.bookId()));
        book.decrementCopy();
        return loans.save(new BookLoan(UUID.randomUUID(), TenantContext.require(), req.schoolId(), req.bookId(), req.borrowerId(), req.dueDate()));
    }

    @PostMapping("/loans/{id}/return")
    @PreAuthorize("hasAnyRole('LIBRARIAN','SCHOOL_ADMIN','PLATFORM_ADMIN')")
    @Transactional
    public BookLoan returnLoan(@PathVariable UUID id) {
        var loan = loans.findById(id).orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + id));
        access.require(loan.getSchoolId());
        loan.markReturned(LocalDate.now());
        books.findById(loan.getBookId()).ifPresent(Book::incrementCopy);
        return loan;
    }
}
