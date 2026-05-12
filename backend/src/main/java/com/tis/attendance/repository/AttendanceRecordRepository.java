package com.tis.attendance.repository;

import com.tis.attendance.entity.AttendanceRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for AttendanceRecord entity.
 */
@Repository
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {

    List<AttendanceRecord> findByUserId(Long userId);

    Page<AttendanceRecord> findByUserId(Long userId, Pageable pageable);

    List<AttendanceRecord> findByUserIdAndDateBetweenOrderByDateDesc(
        Long userId,
        LocalDate startDate,
        LocalDate endDate
    );

    Optional<AttendanceRecord> findByUserIdAndDate(Long userId, LocalDate date);

    @Query("SELECT ar FROM AttendanceRecord ar WHERE ar.user.id = :userId AND ar.date = :date")
    Optional<AttendanceRecord> findTodayRecord(@Param("userId") Long userId, @Param("date") LocalDate date);

    List<AttendanceRecord> findByDate(LocalDate date);

    List<AttendanceRecord> findByDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT ar FROM AttendanceRecord ar WHERE ar.user.department.id = :departmentId AND ar.date BETWEEN :startDate AND :endDate")
    List<AttendanceRecord> findByDepartmentIdAndDateBetween(
        @Param("departmentId") Long departmentId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    long countByDateAndStatus(LocalDate date, String status);

    @Query("SELECT ar FROM AttendanceRecord ar WHERE ar.date = :date AND ar.checkInTime > :time")
    List<AttendanceRecord> findLateArrivals(@Param("date") LocalDate date, @Param("time") String time);
}