package com.liquorlux.service;

import com.liquorlux.dto.OtpDeliveryStatus;
import com.liquorlux.dto.OtpSentResponse;
import com.liquorlux.entity.LoginOtp;
import com.liquorlux.entity.User;
import com.liquorlux.exception.BadRequestException;
import com.liquorlux.repository.LoginOtpRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final LoginOtpRepository loginOtpRepository;
    private final EmailService emailService;
    private final SmsService smsService;

    @Value("${app.otp.show-in-app:true}")
    private boolean showInApp;

    @Value("${app.otp.dev-mode:true}")
    private boolean devMode;

    @Transactional
    public OtpSentResponse createAndSendLoginOtp(User user) {
        loginOtpRepository.deleteByExpiresAtBefore(LocalDateTime.now());

        String otp = generateOtp();
        String sessionId = UUID.randomUUID().toString();

        LoginOtp loginOtp = LoginOtp.builder()
                .sessionId(sessionId)
                .user(user)
                .otpCode(otp)
                .expiresAt(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES))
                .used(false)
                .build();

        loginOtpRepository.save(loginOtp);

        OtpDeliveryStatus emailResult = emailService.sendOtp(user.getEmail(), otp);
        OtpDeliveryStatus smsResult = smsService.sendOtp(user.getPhone(), otp);

        boolean emailSent = emailResult.isEmailSent();
        boolean smsSent = smsResult.isSmsSent();

        OtpSentResponse.OtpSentResponseBuilder builder = OtpSentResponse.builder()
                .sessionId(sessionId)
                .maskedEmail(EmailService.maskEmail(user.getEmail()))
                .maskedPhone(SmsService.maskPhone(user.getPhone()))
                .expiresInSeconds(OTP_EXPIRY_MINUTES * 60)
                .emailSent(emailSent)
                .smsSent(smsSent);

        if (showInApp) {
            builder.inAppOtp(otp);
            builder.devOtp(otp);
            builder.message(buildMessage(user, emailSent, smsSent, true));
            log.info("In-app OTP for {} / {}: {}", user.getEmail(), user.getPhone(), otp);
        } else if (emailSent || smsSent) {
            builder.message(buildMessage(user, emailSent, smsSent, false));
        } else if (devMode) {
            builder.inAppOtp(otp);
            builder.devOtp(otp);
            builder.message("OTP displayed below. Configure MAIL_* and SMS_* in .env for email/SMS delivery.");
        } else {
            throw new BadRequestException("Could not deliver OTP. Check your email/SMS configuration.");
        }

        return builder.build();
    }

    private String buildMessage(User user, boolean emailSent, boolean smsSent, boolean inApp) {
        if (inApp) {
            return "Your OTP is shown below. Also sent to "
                    + EmailService.maskEmail(user.getEmail())
                    + (emailSent ? " ✓" : "")
                    + " and phone "
                    + SmsService.maskPhone(user.getPhone())
                    + (smsSent ? " ✓" : "");
        }
        if (emailSent && smsSent) return "OTP sent to your email and phone.";
        if (emailSent) return "OTP sent to your email inbox.";
        if (smsSent) return "OTP sent to your phone via SMS.";
        return "Enter your OTP below.";
    }

    @Transactional
    public User verifyLoginOtp(String sessionId, String otp) {
        LoginOtp loginOtp = loginOtpRepository
                .findBySessionIdAndUsedFalseAndExpiresAtAfter(sessionId, LocalDateTime.now())
                .orElseThrow(() -> new BadRequestException("OTP expired or invalid session. Please login again."));

        if (!loginOtp.getOtpCode().equals(otp)) {
            throw new BadRequestException("Invalid OTP. Please try again.");
        }

        loginOtp.setUsed(true);
        loginOtpRepository.save(loginOtp);

        return loginOtp.getUser();
    }

    @Transactional
    public OtpSentResponse resendOtp(String sessionId) {
        LoginOtp existing = loginOtpRepository
                .findBySessionIdAndUsedFalseAndExpiresAtAfter(sessionId, LocalDateTime.now())
                .orElseThrow(() -> new BadRequestException("Session expired. Please login again."));

        existing.setUsed(true);
        loginOtpRepository.save(existing);

        return createAndSendLoginOtp(existing.getUser());
    }

    private String generateOtp() {
        return String.valueOf(100000 + RANDOM.nextInt(900000));
    }
}
