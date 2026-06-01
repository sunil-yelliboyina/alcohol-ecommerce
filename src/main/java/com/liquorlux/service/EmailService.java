package com.liquorlux.service;

import com.liquorlux.dto.OtpDeliveryStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabledFlag;

    @Autowired
    public EmailService(@Autowired(required = false) JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public OtpDeliveryStatus sendOtp(String toEmail, String otp) {
        if (!isConfigured()) {
            log.warn("Email OTP not configured. Set MAIL_ENABLED=true, MAIL_USERNAME, MAIL_PASSWORD in .env");
            return OtpDeliveryStatus.builder()
                    .emailSent(false)
                    .emailError("Email service not configured")
                    .build();
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("LiquorLux — Your Login OTP");
            message.setText(buildEmailBody(otp));
            mailSender.send(message);
            log.info("Real-time OTP email sent to {}", maskEmail(toEmail));
            return OtpDeliveryStatus.builder().emailSent(true).build();
        } catch (Exception e) {
            log.error("Failed to send OTP email to {}: {}", maskEmail(toEmail), e.getMessage());
            return OtpDeliveryStatus.builder()
                    .emailSent(false)
                    .emailError("Email delivery failed: " + e.getMessage())
                    .build();
        }
    }

    private boolean isConfigured() {
        if (!mailEnabledFlag) return false;
        if (mailSender == null) return false;
        return fromEmail != null && !fromEmail.isBlank()
                && mailPassword != null && !mailPassword.isBlank();
    }

    private String buildEmailBody(String otp) {
        return """
                Hello,

                Your LiquorLux login verification code is:

                    %s

                This code expires in 5 minutes. Do not share it with anyone.

                If you did not request this, please ignore this email.

                — LiquorLux Team
                """.formatted(otp);
    }

    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) return "***";
        String[] parts = email.split("@");
        String local = parts[0];
        String masked = local.length() <= 2
                ? local.charAt(0) + "***"
                : local.charAt(0) + "***" + local.charAt(local.length() - 1);
        return masked + "@" + parts[1];
    }
}
