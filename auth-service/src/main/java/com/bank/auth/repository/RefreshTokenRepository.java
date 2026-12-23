package com.bank.auth.repository;

import com.bank.auth.entity.RefreshTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, UUID> {
    Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);

    @Modifying
    @Query("""
        UPDATE RefreshTokenEntity rt
        SET rt.revokedAt = :now
        WHERE rt.user.id = :userId AND rt.revokedAt IS NULL
        """)
    int revokeAllActiveByUserId(@Param("userId") UUID userId, @Param("now") Instant now);
}