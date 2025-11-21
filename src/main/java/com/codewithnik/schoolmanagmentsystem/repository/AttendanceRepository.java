package com.codewithnik.schoolmanagmentsystem.repository;

import com.codewithnik.schoolmanagmentsystem.entity.Attendance;
import com.codewithnik.schoolmanagmentsystem.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByTeacherAndAttendanceDate(Teacher teacher, LocalDate attendanceDate);

    List<Attendance> findByTeacherAndAttendanceDateBetween(
            Teacher teacher,
            LocalDate startDate,
            LocalDate endDate
    );

    @Query("SELECT a FROM Attendance a WHERE a.teacher.id = :teacherId " +
            "AND a.attendanceDate BETWEEN :startDate AND :endDate " +
            "ORDER BY a.attendanceDate DESC")
    List<Attendance> findTeacherAttendanceInDateRange(
            @Param("teacherId") Long teacherId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT a FROM Attendance a WHERE a.teacher.id = :teacherId " +
            "AND a.attendanceDate = :date")
    Optional<Attendance> findDailyAttendance(
            @Param("teacherId") Long teacherId,
            @Param("date") LocalDate date
    );
}