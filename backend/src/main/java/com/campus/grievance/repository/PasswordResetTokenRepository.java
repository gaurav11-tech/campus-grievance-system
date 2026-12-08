package com.campus.grievance.repository;

import com.campus.grievance.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenHashAndConsumedFalse(String tokenHash);

    @Modifying
    @Query("UPDATE PasswordResetToken p SET p.consumed = true WHERE p.user.id = :userId AND p.consumed = false")
    void invalidateActiveTokensForUser(@Param("userId") Long userId);
}
