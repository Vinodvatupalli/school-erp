package com.schoolerp.library.repository;

import com.schoolerp.library.domain.BookLoan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface BookLoanRepository extends JpaRepository<BookLoan, UUID> {
}
