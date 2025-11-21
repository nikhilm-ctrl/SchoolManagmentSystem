package com.codewithnik.schoolmanagmentsystem.service.impl;


import com.codewithnik.schoolmanagmentsystem.entity.Attendance;
import com.codewithnik.schoolmanagmentsystem.entity.Teacher;
import com.codewithnik.schoolmanagmentsystem.exception.BadRequestException;
import com.codewithnik.schoolmanagmentsystem.exception.ResourceNotFoundException;
import com.codewithnik.schoolmanagmentsystem.repository.AttendanceRepository;
import com.codewithnik.schoolmanagmentsystem.repository.TeacherRepository;
import com.codewithnik.schoolmanagmentsystem.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j

public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final TeacherRepository teacherRepository;

    @Override
    @Transactional
    public Attendance markAttendance(Attendance attendance) {
        log.info("Marking attendance for teacher ID: {} on date: {}",
                attendance.getTeacher().getId(), attendance.getAttendanceDate());

        Teacher teacher = teacherRepository.findById(attendance.getTeacher().getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Teacher not found with ID: " + attendance.getTeacher().getId()));

        Optional<Attendance> existingAttendance = attendanceRepository
                .findByTeacherAndAttendanceDate(teacher, attendance.getAttendanceDate());

        if (existingAttendance.isPresent()) {
            throw new BadRequestException(
                    "Attendance already marked for teacher on date: " + attendance.getAttendanceDate());
        }

        attendance.setTeacher(teacher);
        Attendance savedAttendance = attendanceRepository.save(attendance);
        log.info("Attendance marked successfully with ID: {}", savedAttendance.getId());
        return savedAttendance;
    }

    @Override
    @Transactional(readOnly = true)
    public Attendance getDailyAttendance(Long teacherId, LocalDate date) {
        log.info("Fetching daily attendance for teacher ID: {} on date: {}", teacherId, date);

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with ID: " + teacherId));

        return attendanceRepository.findByTeacherAndAttendanceDate(teacher, date)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Attendance not found for teacher ID: " + teacherId + " on date: " + date));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Attendance> getLast30DaysAttendance(Long teacherId) {
        log.info("Fetching last 30 days attendance for teacher ID: {}", teacherId);

        if (!teacherRepository.existsById(teacherId)) {
            throw new ResourceNotFoundException("Teacher not found with ID: " + teacherId);
        }

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);

        return attendanceRepository.findTeacherAttendanceInDateRange(teacherId, startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Attendance> getAttendanceByDateRange(Long teacherId, LocalDate startDate, LocalDate endDate) {
        log.info("Fetching attendance for teacher ID: {} from {} to {}", teacherId, startDate, endDate);

        if (!teacherRepository.existsById(teacherId)) {
            throw new ResourceNotFoundException("Teacher not found with ID: " + teacherId);
        }

        if (startDate.isAfter(endDate)) {
            throw new BadRequestException("Start date cannot be after end date");
        }

        return attendanceRepository.findTeacherAttendanceInDateRange(teacherId, startDate, endDate);
    }
}
