package com.schoolerp.library.repository;

import com.schoolerp.library.domain.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface BookRepository extends JpaRepository<Book, UUID> {
    List<Book> findByTenantIdOrderByTitleAsc(UUID tenantId);
}
