package com.campus.grievance.repository;

import com.campus.grievance.entity.OtpChallenge;
import com.campus.grievance.entity.OtpPurpose;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OtpChallengeRepository extends JpaRepository<OtpChallenge, Long> {

    Optional<OtpChallenge> findTopByEmailAndPurposeAndConsumedFalseOrderByCreatedAtDesc(String email, OtpPurpose purpose);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM OtpChallenge o WHERE o.email = :email AND o.purpose = :purpose AND o.consumed = false ORDER BY o.createdAt DESC")
    List<OtpChallenge> findActiveChallengesForUpdate(@Param("email") String email, @Param("purpose") OtpPurpose purpose);

    long countByEmailAndCreatedAtAfter(String email, LocalDateTime after);

    long countByIpAddressAndCreatedAtAfter(String ipAddress, LocalDateTime after);

    @Modifying
    @Query("UPDATE OtpChallenge o SET o.consumed = true WHERE o.email = :email AND o.purpose = :purpose AND o.consumed = false")
    void invalidateActiveChallenges(@Param("email") String email, @Param("purpose") OtpPurpose purpose);
}
