package com.codewithnik.schoolmanagmentsystem.service;

import com.codewithnik.schoolmanagmentsystem.entity.Teacher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TeacherService {

    Teacher addTeacher(Teacher teacher);

    Teacher updateTeacher(Long id, Teacher teacher);

    Teacher getTeacherById(Long id);

    Page<Teacher> getAllTeachers(Pageable pageable);

    Page<Teacher> getTeachersByFilters(
            String className,
            String subjectName,
            Pageable pageable
    );

    void deleteTeacher(Long id);
}
