package com.liquorlux.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtpDeliveryStatus {
    private boolean emailSent;
    private boolean smsSent;
    private String emailError;
    private String smsError;
}
