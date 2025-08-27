package com.library.management.repository;

import com.library.management.entity.Librarian;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Librarian entity operations
 */
@Repository
public interface LibrarianRepository extends JpaRepository<Librarian, Integer> {

    Optional<Librarian> findByEmail(String email);
    
    @Query("SELECT l FROM Librarian l WHERE LOWER(l.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Librarian> findByNameContainingIgnoreCase(@Param("name") String name);
    
    boolean existsByEmail(String email);
    
    @Query("SELECT l, COUNT(bs) as sessionCount FROM Librarian l " +
           "LEFT JOIN l.borrowSessions bs " +
           "GROUP BY l.id " +
           "ORDER BY sessionCount DESC")
    List<Object[]> findLibrariansWithSessionCounts();
}