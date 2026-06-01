package com.liquorlux.repository;

import com.liquorlux.entity.LoginOtp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface LoginOtpRepository extends JpaRepository<LoginOtp, Long> {

    Optional<LoginOtp> findBySessionIdAndUsedFalseAndExpiresAtAfter(String sessionId, LocalDateTime now);

    void deleteByExpiresAtBefore(LocalDateTime cutoff);
}
