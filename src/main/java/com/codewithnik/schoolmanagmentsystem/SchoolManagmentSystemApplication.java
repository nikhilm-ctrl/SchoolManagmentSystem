package com.codewithnik.schoolmanagmentsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.util.TimeZone;

@SpringBootApplication
@EnableJpaRepositories("com.codewithnik.schoolmanagmentsystem.repository")
@EntityScan("com.codewithnik.schoolmanagmentsystem.entity")
@EnableJpaAuditing
public class SchoolManagmentSystemApplication {

    public static void main(String[] args) {
        // Set JVM default timezone to UTC to prevent PostgreSQL timezone issues
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

        SpringApplication.run(SchoolManagmentSystemApplication.class, args);

        System.out.println("==============================================");
        System.out.println("School Management System Started Successfully!");
        System.out.println("API Base URL: http://localhost:8089/api/v1");
        System.out.println("==============================================");
    }

}
