package com.tis.attendance.repository;

import com.tis.attendance.entity.LeaveRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for LeaveRequest entity.
 */
@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByUserId(Long userId);

    Page<LeaveRequest> findByUserId(Long userId, Pageable pageable);

    List<LeaveRequest> findByStatus(String status);

    List<LeaveRequest> findByStatusOrderByCreatedAtDesc(String status);

    List<LeaveRequest> findByDepartmentId(Long departmentId);

    List<LeaveRequest> findByStartDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT lr FROM LeaveRequest lr WHERE " +
           "(lr.startDate BETWEEN :startDate AND :endDate OR " +
           "lr.endDate BETWEEN :startDate AND :endDate OR " +
           "lr.startDate <= :startDate AND lr.endDate >= :endDate) " +
           "AND lr.status IN :statuses")
    List<LeaveRequest> findLeaveRequestsInDateRange(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("statuses") List<String> statuses
    );

    long countByStatus(String status);

    @Query("SELECT lr FROM LeaveRequest lr WHERE :date BETWEEN lr.startDate AND lr.endDate AND lr.status = 'APPROVED'")
    List<LeaveRequest> findUsersOnLeave(@Param("date") LocalDate date);
}