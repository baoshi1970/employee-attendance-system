package com.tis.attendance.repository;

import com.tis.attendance.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Department entity.
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, UUID> {

    Optional<Department> findByCode(String code);

    List<Department> findByManagerId(UUID managerId);

    @Query("SELECT d FROM Department d WHERE d.manager.id IS NULL")
    List<Department> findDepartmentsWithoutManager();

    @Query("SELECT COUNT(u) FROM User u WHERE u.department.id = :departmentId")
    long countUsersByDepartment(@Param("departmentId") UUID departmentId);
}