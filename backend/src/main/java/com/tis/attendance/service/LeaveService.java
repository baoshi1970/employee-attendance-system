package com.tis.attendance.service;

import com.tis.attendance.entity.LeaveRequest;
import com.tis.attendance.entity.User;
import com.tis.attendance.repository.LeaveRequestRepository;
import com.tis.attendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final UserRepository userRepository;

    @Transactional
    public LeaveRequest createRequest(LeaveRequest leaveRequest, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        leaveRequest.setUser(user);
        leaveRequest.setStatus("PENDING");
        leaveRequest.setCreatedAt(java.time.LocalDateTime.now());

        return leaveRequestRepository.save(leaveRequest);
    }

    @Transactional
    public LeaveRequest approveRequest(Long requestId, String approverComments) {
        LeaveRequest request = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Leave request not found"));

        if ("APPROVED".equals(request.getStatus()) || "REJECTED".equals(request.getStatus())) {
            throw new RuntimeException("Request already processed");
        }

        request.setStatus("APPROVED");
        request.setApproverComments(approverComments);
        request.setProcessedAt(java.time.LocalDateTime.now());

        return leaveRequestRepository.save(request);
    }

    @Transactional
    public LeaveRequest rejectRequest(Long requestId, String rejectReason) {
        LeaveRequest request = leaveRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Leave request not found"));

        if ("APPROVED".equals(request.getStatus()) || "REJECTED".equals(request.getStatus())) {
            throw new RuntimeException("Request already processed");
        }

        request.setStatus("REJECTED");
        request.setApproverComments(rejectReason);
        request.setProcessedAt(java.time.LocalDateTime.now());

        return leaveRequestRepository.save(request);
    }

    public List<LeaveRequest> findByUserId(Long userId) {
        return leaveRequestRepository.findByUserId(userId);
    }

    public Page<LeaveRequest> findByUserId(Long userId, Pageable pageable) {
        return leaveRequestRepository.findByUserId(userId, pageable);
    }

    public List<LeaveRequest> findByStatus(String status) {
        return leaveRequestRepository.findByStatus(status);
    }

    public List<LeaveRequest> findPendingRequests() {
        return leaveRequestRepository.findByStatus("PENDING");
    }

    public List<LeaveRequest> findByDepartment(Long departmentId) {
        return leaveRequestRepository.findByDepartmentId(departmentId);
    }

    public List<LeaveRequest> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return leaveRequestRepository.findByStartDateBetween(startDate, endDate);
    }

    public Optional<LeaveRequest> findById(Long id) {
        return leaveRequestRepository.findById(id);
    }

    public List<LeaveRequest> findAll() {
        return leaveRequestRepository.findAll();
    }

    public Page<LeaveRequest> findAll(Pageable pageable) {
        return leaveRequestRepository.findAll(pageable);
    }

    public LeaveRequest update(Long id, LeaveRequest leaveRequest) {
        LeaveRequest existingRequest = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave request not found"));

        if (!"PENDING".equals(existingRequest.getStatus())) {
            throw new RuntimeException("Cannot update processed request");
        }

        existingRequest.setLeaveType(leaveRequest.getLeaveType());
        existingRequest.setStartDate(leaveRequest.getStartDate());
        existingRequest.setEndDate(leaveRequest.getEndDate());
        existingRequest.setReason(leaveRequest.getReason());

        return leaveRequestRepository.save(existingRequest);
    }

    @Transactional
    public void delete(Long id) {
        LeaveRequest request = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave request not found"));

        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("Cannot delete processed request");
        }

        leaveRequestRepository.deleteById(id);
    }

    public long countByStatus(String status) {
        return leaveRequestRepository.countByStatus(status);
    }

    public List<LeaveRequest> findTodayOnLeave() {
        return leaveRequestRepository.findUsersOnLeave(LocalDate.now());
    }
}
