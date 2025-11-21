package com.codewithnik.schoolmanagmentsystem.service.impl;
import com.codewithnik.schoolmanagmentsystem.entity.SchoolClass;
import com.codewithnik.schoolmanagmentsystem.entity.Subject;
import com.codewithnik.schoolmanagmentsystem.entity.Teacher;
import com.codewithnik.schoolmanagmentsystem.exception.BadRequestException;
import com.codewithnik.schoolmanagmentsystem.exception.ResourceNotFoundException;
import com.codewithnik.schoolmanagmentsystem.repository.ClassRepository;
import com.codewithnik.schoolmanagmentsystem.repository.SubjectRepository;
import com.codewithnik.schoolmanagmentsystem.repository.TeacherRepository;
import com.codewithnik.schoolmanagmentsystem.service.TeacherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final SubjectRepository  subjectRepository;
    private final ClassRepository classRepository;

    @Override
    @Transactional
    public Teacher addTeacher(Teacher teacher) {
        log.info("Adding new teacher with email: {}", teacher.getEmail());

        if (teacherRepository.findByEmail(teacher.getEmail()).isPresent()) {
            throw new BadRequestException("Teacher with email " + teacher.getEmail() + " already exists");
        }

        resolveSubjects(teacher);
        resolveClasses(teacher);

        Teacher savedTeacher = teacherRepository.save(teacher);
        log.info("Teacher added successfully with ID: {}", savedTeacher.getId());
        return savedTeacher;
    }

    @Override
    @Transactional
    public Teacher updateTeacher(Long id, Teacher teacher) {
        log.info("Updating teacher with ID: {}", id);

        Teacher existingTeacher = getTeacherById(id);

        if (!existingTeacher.getEmail().equals(teacher.getEmail()) &&
                teacherRepository.findByEmail(teacher.getEmail()).isPresent()) {
            throw new BadRequestException("Email " + teacher.getEmail() + " is already in use");
        }

        existingTeacher.setFirstName(teacher.getFirstName());
        existingTeacher.setLastName(teacher.getLastName());
        existingTeacher.setEmail(teacher.getEmail());
        existingTeacher.setPhone(teacher.getPhone());
        existingTeacher.setDateOfBirth(teacher.getDateOfBirth());
        existingTeacher.setHireDate(teacher.getHireDate());
        existingTeacher.setStatus(teacher.getStatus());

        existingTeacher.getSubjects().clear();
        existingTeacher.getClasses().clear();

        resolveSubjects(teacher);
        resolveClasses(teacher);

        existingTeacher.setSubjects(teacher.getSubjects());
        existingTeacher.setClasses(teacher.getClasses());

        Teacher updatedTeacher = teacherRepository.save(existingTeacher);
        log.info("Teacher updated successfully with ID: {}", updatedTeacher.getId());
        return updatedTeacher;
    }

    @Override
    @Transactional(readOnly = true)
    public Teacher getTeacherById(Long id) {
        log.info("Fetching teacher with ID: {}", id);
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with ID: " + id));

        // Force initialization of lazy collections
        teacher.getSubjects().size();
        teacher.getClasses().size();

        return teacher;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Teacher> getAllTeachers(Pageable pageable) {
        log.info("Fetching all teachers with pagination");
        return teacherRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Teacher> getTeachersByFilters(String className, String subjectName, Pageable pageable) {
        log.info("Fetching teachers with filters - Class: {}, Subject: {}", className, subjectName);

        if (className != null && subjectName != null) {
            return teacherRepository.findByFilters(className, subjectName, pageable);
        } else if (className != null) {
            return teacherRepository.findByClassName(className, pageable);
        } else if (subjectName != null) {
            return teacherRepository.findBySubjectName(subjectName, pageable);
        } else {
            return teacherRepository.findAll(pageable);
        }
    }

    @Override
    @Transactional
    public void deleteTeacher(Long id) {
        log.info("Deleting teacher with ID: {}", id);
        Teacher teacher = getTeacherById(id);
        teacherRepository.delete(teacher);
        log.info("Teacher deleted successfully with ID: {}", id);
    }

    private void resolveSubjects(Teacher teacher) {
        if (teacher.getSubjects() != null && !teacher.getSubjects().isEmpty()) {
            Set<Subject> resolvedSubjects = new HashSet<>();
            for (Subject subject : teacher.getSubjects()) {
                Subject existingSubject = subject.getId() != null
                        ? subjectRepository.findById(subject.getId()).orElse(null)
                        : subjectRepository.findByName(subject.getName()).orElse(null);

                if (existingSubject != null) {
                    resolvedSubjects.add(existingSubject);
                } else {
                    resolvedSubjects.add(subjectRepository.save(subject));
                }
            }
            teacher.setSubjects(resolvedSubjects);
        }
    }

    private void resolveClasses(Teacher teacher) {
        if (teacher.getClasses() != null && !teacher.getClasses().isEmpty()) {
            Set<SchoolClass> resolvedClasses = new HashSet<>();
            for (SchoolClass schoolClass : teacher.getClasses()) {
                SchoolClass existingClass = schoolClass.getId() != null
                        ? classRepository.findById(schoolClass.getId()).orElse(null)
                        : classRepository.findByName(schoolClass.getName()).orElse(null);

                if (existingClass != null) {
                    resolvedClasses.add(existingClass);
                } else {
                    resolvedClasses.add(classRepository.save(schoolClass));
                }
            }
            teacher.setClasses(resolvedClasses);
        }
    }
}