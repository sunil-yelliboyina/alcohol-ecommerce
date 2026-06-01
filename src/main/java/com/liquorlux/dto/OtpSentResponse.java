package com.liquorlux.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtpSentResponse {

    private String sessionId;
    private String message;
    private String maskedEmail;
    private String maskedPhone;
    private int expiresInSeconds;

    private boolean emailSent;
    private boolean smsSent;

    /** OTP shown inside the app (always when in-app delivery enabled) */
    private String inAppOtp;

    /** Legacy dev fallback field */
    private String devOtp;
}
