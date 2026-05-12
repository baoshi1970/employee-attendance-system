package com.tis.attendance.controller;

import com.tis.attendance.entity.AttendanceRecord;
import com.tis.attendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/check-in/{userId}")
    public ResponseEntity<AttendanceRecord> checkIn(
            @PathVariable Long userId,
            @RequestBody(required = false) String qrCodeData) {
        AttendanceRecord record = attendanceService.checkIn(userId, qrCodeData);
        return ResponseEntity.ok(record);
    }

    @PostMapping("/check-out/{userId}")
    public ResponseEntity<AttendanceRecord> checkOut(@PathVariable Long userId) {
        AttendanceRecord record = attendanceService.checkOut(userId);
        return ResponseEntity.ok(record);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AttendanceRecord>> getUserAttendance(@PathVariable Long userId) {
        List<AttendanceRecord> records = attendanceService.findByUserId(userId);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/user/{userId}/page")
    public ResponseEntity<Page<AttendanceRecord>> getUserAttendancePaginated(
            @PathVariable Long userId,
            Pageable pageable) {
        Page<AttendanceRecord> records = attendanceService.findByUserId(userId, pageable);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/user/{userId}/date/{date}")
    public ResponseEntity<AttendanceRecord> getUserAttendanceByDate(
            @PathVariable Long userId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        AttendanceRecord record = attendanceService.findByUserIdAndDate(userId, date)
                .orElseThrow(() -> new RuntimeException("Attendance record not found"));
        return ResponseEntity.ok(record);
    }

    @GetMapping("/range")
    public ResponseEntity<List<AttendanceRecord>> getAttendanceByRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<AttendanceRecord> records = attendanceService.findByDateRange(startDate, endDate);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/department/{departmentId}/range")
    public ResponseEntity<List<AttendanceRecord>> getDepartmentAttendanceByRange(
            @PathVariable Long departmentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<AttendanceRecord> records = attendanceService.findByDepartmentAndDateRange(
                departmentId, startDate, endDate);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AttendanceRecord> getAttendanceById(@PathVariable Long id) {
        AttendanceRecord record = attendanceService.findById(id);
        return ResponseEntity.ok(record);
    }

    @GetMapping
    public ResponseEntity<List<AttendanceRecord>> getAllAttendance() {
        List<AttendanceRecord> records = attendanceService.findAll();
        return ResponseEntity.ok(records);
    }

    @GetMapping("/page")
    public ResponseEntity<Page<AttendanceRecord>> getAllAttendancePaginated(Pageable pageable) {
        Page<AttendanceRecord> records = attendanceService.findAll(pageable);
        return ResponseEntity.ok(records);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AttendanceRecord> updateAttendance(
            @PathVariable Long id,
            @RequestBody AttendanceRecord attendanceRecord) {
        AttendanceRecord updated = attendanceService.update(id, attendanceRecord);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAttendance(@PathVariable Long id) {
        attendanceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/today")
    public ResponseEntity<List<AttendanceRecord>> getTodayAttendance() {
        List<AttendanceRecord> records = attendanceService.getTodayAttendance();
        return ResponseEntity.ok(records);
    }

    @GetMapping("/stats/today")
    public ResponseEntity<AttendanceStats> getTodayStats() {
        long presentCount = attendanceService.getTodayPresentCount();
        long absentCount = attendanceService.getTodayAbsentCount();

        return ResponseEntity.ok(new AttendanceStats(presentCount, absentCount));
    }

    @GetMapping("/late-arrivals/{date}")
    public ResponseEntity<List<AttendanceRecord>> getLateArrivals(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<AttendanceRecord> records = attendanceService.getLateArrivals(date);
        return ResponseEntity.ok(records);
    }

    record AttendanceStats(long presentCount, long absentCount) {}
}
