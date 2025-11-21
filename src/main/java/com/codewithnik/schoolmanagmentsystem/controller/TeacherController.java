package com.codewithnik.schoolmanagmentsystem.controller;


import com.codewithnik.schoolmanagmentsystem.entity.Teacher;
import com.codewithnik.schoolmanagmentsystem.service.TeacherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/teachers")
@RequiredArgsConstructor
@Slf4j
public class TeacherController {

    private final TeacherService teacherService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> addTeacher(@Valid @RequestBody Teacher teacher) {
        log.info("REST request to add new teacher");
        Teacher savedTeacher = teacherService.addTeacher(teacher);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Teacher added successfully");
        response.put("data", savedTeacher);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateTeacher(
            @PathVariable Long id,
            @Valid @RequestBody Teacher teacher) {
        log.info("REST request to update teacher with ID: {}", id);
        Teacher updatedTeacher = teacherService.updateTeacher(id, teacher);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Teacher updated successfully");
        response.put("data", updatedTeacher);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getTeacher(@PathVariable Long id) {
        log.info("REST request to get teacher with ID: {}", id);
        Teacher teacher = teacherService.getTeacherById(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", teacher);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllTeachers(
            @RequestParam(required = false) String class_name,
            @RequestParam(required = false) String subject,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir) {

        log.info("REST request to get all teachers with filters - Class: {}, Subject: {}",
                class_name, subject);

        Sort sort = sortDir.equalsIgnoreCase("DESC")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Teacher> teachersPage = teacherService.getTeachersByFilters(
                class_name, subject, pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", teachersPage.getContent());
        response.put("currentPage", teachersPage.getNumber());
        response.put("totalPages", teachersPage.getTotalPages());
        response.put("totalItems", teachersPage.getTotalElements());
        response.put("pageSize", teachersPage.getSize());

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteTeacher(@PathVariable Long id) {
        log.info("REST request to delete teacher with ID: {}", id);
        teacherService.deleteTeacher(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Teacher deleted successfully");

        return ResponseEntity.ok(response);
    }
}
