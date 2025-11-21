package com.codewithnik.schoolmanagmentsystem.service;

import com.codewithnik.schoolmanagmentsystem.entity.Attendance;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {

    Attendance markAttendance(Attendance attendance);

    Attendance getDailyAttendance(Long teacherId, LocalDate date);

    List<Attendance> getLast30DaysAttendance(Long teacherId);

    List<Attendance> getAttendanceByDateRange(Long teacherId, LocalDate startDate, LocalDate endDate);
}
