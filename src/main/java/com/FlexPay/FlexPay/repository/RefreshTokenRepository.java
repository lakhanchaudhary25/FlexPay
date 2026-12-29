package com.FlexPay.FlexPay.repository;

import com.FlexPay.FlexPay.entities.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Modifying
    @Query("""
    UPDATE RefreshToken r
    SET r.revokedAt = :revokedAt
    WHERE r.user.id = :userId
      AND r.revokedAt IS NULL
    """)
    int revokeActiveTokensByUserId(
            @Param("userId") Long userId,
            @Param("revokedAt") Instant revokedAt
    );

    @Modifying
    @Query("""
    UPDATE RefreshToken r
    SET r.revokedAt = :revokedAt
    WHERE r.familyId = :familyId
      AND r.revokedAt IS NULL
""")
    int revokeActiveTokensByFamilyId(
            @Param("familyId") UUID familyId,
            @Param("revokedAt") Instant revokedAt
    );
    List<RefreshToken> findAllByFamilyId(UUID familyId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT r FROM RefreshToken r
    WHERE r.tokenHash = :tokenHash
""")
    Optional<RefreshToken> findByTokenHashForUpdate(
            @Param("tokenHash") String tokenHash
    );
}
