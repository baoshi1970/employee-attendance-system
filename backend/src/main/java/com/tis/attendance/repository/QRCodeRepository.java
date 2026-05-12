package com.tis.attendance.repository;

import com.tis.attendance.entity.QRCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for QRCode entity.
 */
@Repository
public interface QRCodeRepository extends JpaRepository<QRCode, UUID> {

    Optional<QRCode> findByCodeData(String codeData);

    List<QRCode> findByUserId(UUID userId);

    @Query("SELECT qr FROM QRCode qr WHERE qr.user.id = :userId AND qr.isActive = true AND qr.expiresAt > :now")
    List<QRCode> findActiveCodesByUser(@Param("userId") UUID userId, @Param("now") LocalDateTime now);

    @Query("SELECT qr FROM QRCode qr WHERE qr.isActive = true AND qr.expiresAt > :now")
    List<QRCode> findActiveCodes(@Param("now") LocalDateTime now);

    @Query("SELECT qr FROM QRCode qr WHERE qr.expiresAt < :now")
    List<QRCode> findExpiredCodes(@Param("now") LocalDateTime now);

    @Query("SELECT COUNT(qr) FROM QRCode qr WHERE qr.user.id = :userId AND qr.issuedAt > :since")
    long countCodesIssuedToUserSince(@Param("userId") UUID userId, @Param("since") LocalDateTime since);

    boolean existsByCodeData(String codeData);
}