package com.codewithnik.schoolmanagmentsystem.controller;
import com.codewithnik.schoolmanagmentsystem.entity.Attendance;
import com.codewithnik.schoolmanagmentsystem.service.AttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/attendance")
@RequiredArgsConstructor
@Slf4j
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> markAttendance(@Valid @RequestBody Attendance attendance) {
        log.info("REST request to mark attendance");
        Attendance savedAttendance = attendanceService.markAttendance(attendance);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Attendance marked successfully");
        response.put("data", savedAttendance);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/teacher/{teacherId}/daily")
    public ResponseEntity<Map<String, Object>> getDailyAttendance(
            @PathVariable Long teacherId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        log.info("REST request to get daily attendance for teacher ID: {} on date: {}",
                teacherId, date);

        Attendance attendance = attendanceService.getDailyAttendance(teacherId, date);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", attendance);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/teacher/{teacherId}/monthly")
    public ResponseEntity<Map<String, Object>> getMonthlyAttendance(
            @PathVariable Long teacherId,
            @RequestParam(defaultValue = "30") int days) {

        log.info("REST request to get last {} days attendance for teacher ID: {}",
                days, teacherId);

        List<Attendance> attendanceList = days == 30
                ? attendanceService.getLast30DaysAttendance(teacherId)
                : attendanceService.getAttendanceByDateRange(
                teacherId,
                LocalDate.now().minusDays(days),
                LocalDate.now());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", attendanceList);
        response.put("totalRecords", attendanceList.size());
        response.put("days", days);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/teacher/{teacherId}/range")
    public ResponseEntity<Map<String, Object>> getAttendanceByDateRange(
            @PathVariable Long teacherId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        log.info("REST request to get attendance for teacher ID: {} from {} to {}",
                teacherId, startDate, endDate);

        List<Attendance> attendanceList = attendanceService.getAttendanceByDateRange(
                teacherId, startDate, endDate);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", attendanceList);
        response.put("totalRecords", attendanceList.size());
        response.put("startDate", startDate);
        response.put("endDate", endDate);

        return ResponseEntity.ok(response);
    }
}