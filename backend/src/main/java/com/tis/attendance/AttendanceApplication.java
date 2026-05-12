package com.tis.attendance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main application class for Employee Attendance System.
 *
 * This class serves as the entry point for the Spring Boot application
 * and enables core features like JPA auditing and scheduling.
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableScheduling
public class AttendanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AttendanceApplication.class, args);
    }
}