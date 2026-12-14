package com.bit235.wiki.repository;

import com.bit235.wiki.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository layer for {@link Admin}.
 *
 * <p>Spring Data JPA generates the SQL for us (parameter binding protects the
 * application from SQL injection), so no manual SQL strings are needed.</p>
 */
public interface AdminRepository extends JpaRepository<Admin, Long> {

    /** Used by the login check to look up the stored BCrypt hash. */
    Optional<Admin> findByUsername(String username);
}