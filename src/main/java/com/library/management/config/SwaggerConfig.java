package com.library.management.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Swagger/OpenAPI Configuration for Library Management System
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI libraryManagementOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Library Management System API")
                        .description("""
                        Comprehensive Library Management System API providing complete functionality for:
                        
                        **Core Features:**
                        - **Book Management**: Add, update, search, and manage books with lifespan tracking
                        - **Reader Management**: Register readers, track borrowing limits and fines
                        - **Borrowing System**: Complete borrowing and returning workflow with automatic fine calculation
                        - **Room Booking**: Reserve reading rooms for study sessions
                        - **Fine Management**: Automatic calculation based on book categories and overdue days
                        
                        **Business Rules:**
                        - Maximum 10 books per borrowing session
                        - Maximum 50 books per reader at any time
                        - Book lifespan decreases by 1 month each time borrowed
                        - Late fees vary by book category:
                          - Fiction: 100,000đ base + 10,000đ/day
                          - Reference: 200,000đ base + 30,000đ/day
                          - Other categories have different rates
                        
                        **Reporting Capabilities:**
                        - Books due soon and overdue tracking
                        - Popular books and authors statistics
                        - Reader borrowing patterns and fine reports
                        - Room usage statistics
                        
                        **Technical Features:**
                        - RESTful API design with comprehensive validation
                        - PostgreSQL database with Flyway migrations
                        - Object-oriented design with clean architecture
                        - Comprehensive error handling and logging
                        """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Library Management Team")
                                .email("support@library.com")
                                .url("https://library.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:3000/api")
                                .description("Development server")
                ));
    }
}