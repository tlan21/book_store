package com.library.management.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

import java.util.Set;

/**
 * Librarian entity representing library staff members
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Entity
@Table(name = "librarian")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Librarian {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @NotBlank(message = "Librarian name is required")
    @Size(max = 255, message = "Name must not exceed 255 characters")
    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Size(max = 255, message = "Phone must not exceed 255 characters")
    @Column(name = "phone", length = 255)
    private String phone;

    // One-to-many relationship with BorrowSessions
    @OneToMany(mappedBy = "librarian", fetch = FetchType.LAZY)
    private Set<BorrowSessions> borrowSessions;

    /**
     * Constructor without collections to avoid circular references
     */
    public Librarian(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
    }
}