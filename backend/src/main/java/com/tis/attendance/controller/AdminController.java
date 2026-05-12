package com.tis.attendance.controller;

import com.tis.attendance.entity.AttendanceRecord;
import com.tis.attendance.entity.LeaveRequest;
import com.tis.attendance.entity.User;
import com.tis.attendance.service.AttendanceService;
import com.tis.attendance.service.LeaveService;
import com.tis.attendance.service.QRCodeService;
import com.tis.attendance.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminController {

    private final UserService userService;
    private final AttendanceService attendanceService;
    private final LeaveService leaveService;
    private final QRCodeService qrCodeService;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStats> getDashboardStats() {
        long totalEmployees = userService.count();
        long todayPresent = attendanceService.getTodayPresentCount();
        long todayAbsent = attendanceService.getTodayAbsentCount();
        long pendingLeaves = leaveService.countByStatus("PENDING");

        List<LeaveRequest> todayOnLeave = leaveService.findTodayOnLeave();
        List<AttendanceRecord> lateArrivals = attendanceService.getLateArrivals(LocalDate.now());

        DashboardStats stats = new DashboardStats(
                totalEmployees,
                todayPresent,
                todayAbsent,
                pendingLeaves,
                todayOnLeave.size(),
                lateArrivals.size()
        );

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/reports/attendance")
    public ResponseEntity<List<AttendanceRecord>> getAttendanceReport(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        List<AttendanceRecord> records = attendanceService.findByDateRange(startDate, endDate);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/reports/department/{departmentId}")
    public ResponseEntity<List<AttendanceRecord>> getDepartmentReport(
            @PathVariable Long departmentId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        List<AttendanceRecord> records = attendanceService.findByDepartmentAndDateRange(
                departmentId, startDate, endDate);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/reports/leave")
    public ResponseEntity<List<LeaveRequest>> getLeaveReport(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        List<LeaveRequest> requests = leaveService.findByDateRange(startDate, endDate);
        return ResponseEntity.ok(requests);
    }

    @PostMapping("/qrcode/generate")
    public ResponseEntity<Map<String, Object>> generateQRCode(
            @RequestParam String purpose,
            @RequestParam Long createdBy) {
        var qrCode = qrCodeService.generateQRCode(purpose, createdBy);

        Map<String, Object> response = new HashMap<>();
        response.put("id", qrCode.getId());
        response.put("code", qrCode.getCode());
        response.put("image", qrCode.getImageData());
        response.put("purpose", qrCode.getPurpose());
        response.put("isActive", qrCode.getIsActive());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/qrcode/{id}/deactivate")
    public ResponseEntity<Void> deactivateQRCode(@PathVariable Long id) {
        qrCodeService.deactivateQRCode(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/qrcode/{id}/activate")
    public ResponseEntity<Void> activateQRCode(@PathVariable Long id) {
        qrCodeService.activateQRCode(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/qrcode")
    public ResponseEntity<List<Map<String, Object>>> getAllActiveQRCodes() {
        List<Map<String, Object>> qrCodes = qrCodeService.findAllActive().stream()
                .map(qr -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", qr.getId());
                    map.put("code", qr.getCode());
                    map.put("purpose", qr.getPurpose());
                    map.put("isActive", qr.getIsActive());
                    map.put("createdAt", qr.getCreatedAt());
                    return map;
                })
                .toList();

        return ResponseEntity.ok(qrCodes);
    }

    record DashboardStats(
            long totalEmployees,
            long todayPresent,
            long todayAbsent,
            long pendingLeaves,
            long todayOnLeave,
            long lateArrivals
    ) {}
}
