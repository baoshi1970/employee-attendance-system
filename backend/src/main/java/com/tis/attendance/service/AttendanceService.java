package com.tis.attendance.service;

import com.tis.attendance.entity.AttendanceRecord;
import com.tis.attendance.entity.User;
import com.tis.attendance.repository.AttendanceRecordRepository;
import com.tis.attendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRecordRepository attendanceRepository;
    private final UserRepository userRepository;

    @Transactional
    public AttendanceRecord checkIn(Long userId, String qrCodeData) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isActive()) {
            throw new RuntimeException("User account is inactive");
        }

        LocalDate today = LocalDate.now();
        Optional<AttendanceRecord> existingRecord = attendanceRepository
                .findByUserIdAndDate(userId, today);

        if (existingRecord.isPresent()) {
            AttendanceRecord record = existingRecord.get();
            if (record.getCheckInTime() != null) {
                throw new RuntimeException("Already checked in today");
            }
        }

        AttendanceRecord record = existingRecord.orElse(new AttendanceRecord());
        record.setUser(user);
        record.setCheckInTime(LocalDateTime.now());
        record.setDate(today);
        record.setStatus("PRESENT");

        return attendanceRepository.save(record);
    }

    @Transactional
    public AttendanceRecord checkOut(Long userId) {
        AttendanceRecord record = attendanceRepository
                .findByUserIdAndDate(userId, LocalDate.now())
                .orElseThrow(() -> new RuntimeException("No check-in record found for today"));

        if (record.getCheckOutTime() != null) {
            throw new RuntimeException("Already checked out today");
        }

        record.setCheckOutTime(LocalDateTime.now());

        LocalDateTime checkIn = record.getCheckInTime();
        LocalDateTime checkOut = record.getCheckOutTime();
        long hours = java.time.Duration.between(checkIn, checkOut).toHours();
        record.setWorkHours((double) hours);

        return attendanceRepository.save(record);
    }

    public List<AttendanceRecord> findByUserId(Long userId) {
        return attendanceRepository.findByUserId(userId);
    }

    public Page<AttendanceRecord> findByUserId(Long userId, Pageable pageable) {
        return attendanceRepository.findByUserId(userId, pageable);
    }

    public Optional<AttendanceRecord> findByUserIdAndDate(Long userId, LocalDate date) {
        return attendanceRepository.findByUserIdAndDate(userId, date);
    }

    public List<AttendanceRecord> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return attendanceRepository.findByDateBetween(startDate, endDate);
    }

    public List<AttendanceRecord> findByDepartmentAndDateRange(Long departmentId, LocalDate startDate, LocalDate endDate) {
        return attendanceRepository.findByDepartmentIdAndDateBetween(departmentId, startDate, endDate);
    }

    public AttendanceRecord findById(Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attendance record not found"));
    }

    public List<AttendanceRecord> findAll() {
        return attendanceRepository.findAll();
    }

    public Page<AttendanceRecord> findAll(Pageable pageable) {
        return attendanceRepository.findAll(pageable);
    }

    public AttendanceRecord update(Long id, AttendanceRecord attendanceRecord) {
        AttendanceRecord existingRecord = attendanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attendance record not found"));

        existingRecord.setStatus(attendanceRecord.getStatus());
        existingRecord.setRemarks(attendanceRecord.getRemarks());

        return attendanceRepository.save(existingRecord);
    }

    public void delete(Long id) {
        attendanceRepository.deleteById(id);
    }

    public List<AttendanceRecord> getTodayAttendance() {
        return attendanceRepository.findByDate(LocalDate.now());
    }

    public long getTodayPresentCount() {
        return attendanceRepository.countByDateAndStatus(LocalDate.now(), "PRESENT");
    }

    public long getTodayAbsentCount() {
        return attendanceRepository.countByDateAndStatus(LocalDate.now(), "ABSENT");
    }

    public List<AttendanceRecord> getLateArrivals(LocalDate date) {
        return attendanceRepository.findLateArrivals(date);
    }
}
