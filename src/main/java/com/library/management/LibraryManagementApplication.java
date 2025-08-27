package com.library.management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.Contact;

/**
 * Main application class for Library Management System
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "Library Management System API",
        version = "1.0.0",
        description = "Comprehensive Library Management System with book lending, room booking, and fine management",
        contact = @Contact(
            name = "Library Management Team",
            email = "support@library.com"
        )
    )
)
public class LibraryManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(LibraryManagementApplication.class, args);
    }
}