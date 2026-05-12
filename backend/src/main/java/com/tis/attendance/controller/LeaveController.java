package com.tis.attendance.controller;

import com.tis.attendance.entity.LeaveRequest;
import com.tis.attendance.service.LeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/leave")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LeaveController {

    private final LeaveService leaveService;

    @PostMapping("/user/{userId}")
    public ResponseEntity<LeaveRequest> createLeaveRequest(
            @PathVariable Long userId,
            @Valid @RequestBody LeaveRequest leaveRequest) {
        LeaveRequest created = leaveService.createRequest(leaveRequest, userId);
        return ResponseEntity.ok(created);
    }

    @PostMapping("/{requestId}/approve")
    public ResponseEntity<LeaveRequest> approveLeaveRequest(
            @PathVariable Long requestId,
            @RequestBody(required = false) String approverComments) {
        LeaveRequest approved = leaveService.approveRequest(requestId, approverComments);
        return ResponseEntity.ok(approved);
    }

    @PostMapping("/{requestId}/reject")
    public ResponseEntity<LeaveRequest> rejectLeaveRequest(
            @PathVariable Long requestId,
            @RequestBody(required = false) String rejectReason) {
        LeaveRequest rejected = leaveService.rejectRequest(requestId, rejectReason);
        return ResponseEntity.ok(rejected);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<LeaveRequest>> getUserLeaveRequests(@PathVariable Long userId) {
        List<LeaveRequest> requests = leaveService.findByUserId(userId);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/user/{userId}/page")
    public ResponseEntity<Page<LeaveRequest>> getUserLeaveRequestsPaginated(
            @PathVariable Long userId,
            Pageable pageable) {
        Page<LeaveRequest> requests = leaveService.findByUserId(userId, pageable);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<LeaveRequest>> getLeaveRequestsByStatus(@PathVariable String status) {
        List<LeaveRequest> requests = leaveService.findByStatus(status);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<LeaveRequest>> getPendingRequests() {
        List<LeaveRequest> requests = leaveService.findPendingRequests();
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<LeaveRequest>> getDepartmentLeaveRequests(@PathVariable Long departmentId) {
        List<LeaveRequest> requests = leaveService.findByDepartment(departmentId);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/range")
    public ResponseEntity<List<LeaveRequest>> getLeaveRequestsByRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<LeaveRequest> requests = leaveService.findByDateRange(startDate, endDate);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeaveRequest> getLeaveRequestById(@PathVariable Long id) {
        LeaveRequest request = leaveService.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave request not found"));
        return ResponseEntity.ok(request);
    }

    @GetMapping
    public ResponseEntity<List<LeaveRequest>> getAllLeaveRequests() {
        List<LeaveRequest> requests = leaveService.findAll();
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/page")
    public ResponseEntity<Page<LeaveRequest>> getAllLeaveRequestsPaginated(Pageable pageable) {
        Page<LeaveRequest> requests = leaveService.findAll(pageable);
        return ResponseEntity.ok(requests);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LeaveRequest> updateLeaveRequest(
            @PathVariable Long id,
            @Valid @RequestBody LeaveRequest leaveRequest) {
        LeaveRequest updated = leaveService.update(id, leaveRequest);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLeaveRequest(@PathVariable Long id) {
        leaveService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/today-on-leave")
    public ResponseEntity<List<LeaveRequest>> getTodayOnLeave() {
        List<LeaveRequest> requests = leaveService.findTodayOnLeave();
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/stats")
    public ResponseEntity<LeaveStats> getLeaveStats() {
        long pendingCount = leaveService.countByStatus("PENDING");
        long approvedCount = leaveService.countByStatus("APPROVED");
        long rejectedCount = leaveService.countByStatus("REJECTED");

        return ResponseEntity.ok(new LeaveStats(pendingCount, approvedCount, rejectedCount));
    }

    record LeaveStats(long pendingCount, long approvedCount, long rejectedCount) {}
}
