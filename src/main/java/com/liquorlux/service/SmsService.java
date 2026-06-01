package com.liquorlux.service;

import com.liquorlux.dto.OtpDeliveryStatus;
import com.liquorlux.util.PhoneUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class SmsService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${app.sms.enabled:false}")
    private boolean smsEnabled;

    @Value("${app.sms.provider:twilio}")
    private String provider;

    @Value("${app.sms.default-country-code:91}")
    private String defaultCountryCode;

    @Value("${app.twilio.account-sid:}")
    private String twilioAccountSid;

    @Value("${app.twilio.auth-token:}")
    private String twilioAuthToken;

    @Value("${app.twilio.from-number:}")
    private String twilioFromNumber;

    @Value("${app.msg91.auth-key:}")
    private String msg91AuthKey;

    @Value("${app.msg91.template-id:}")
    private String msg91TemplateId;

    public OtpDeliveryStatus sendOtp(String phone, String otp) {
        if (!smsEnabled) {
            log.warn("SMS OTP not configured. Set SMS_ENABLED=true and Twilio/MSG91 credentials in .env");
            return OtpDeliveryStatus.builder()
                    .smsSent(false)
                    .smsError("SMS service not configured")
                    .build();
        }

        try {
            String e164 = PhoneUtil.toE164(phone, defaultCountryCode);

            boolean sent = switch (provider.toLowerCase()) {
                case "msg91" -> sendViaMsg91(e164, otp);
                default -> sendViaTwilio(e164, otp);
            };

            if (sent) {
                log.info("Real-time OTP SMS sent to {}", maskPhone(phone));
                return OtpDeliveryStatus.builder().smsSent(true).build();
            }

            return OtpDeliveryStatus.builder()
                    .smsSent(false)
                    .smsError("SMS provider returned failure")
                    .build();
        } catch (Exception e) {
            log.error("Failed to send OTP SMS to {}: {}", maskPhone(phone), e.getMessage());
            return OtpDeliveryStatus.builder()
                    .smsSent(false)
                    .smsError("SMS delivery failed: " + e.getMessage())
                    .build();
        }
    }

    /** Twilio — works with real phone numbers worldwide (free trial at twilio.com) */
    private boolean sendViaTwilio(String e164Phone, String otp) {
        if (twilioAccountSid.isBlank() || twilioAuthToken.isBlank() || twilioFromNumber.isBlank()) {
            throw new IllegalStateException("Twilio credentials missing (TWILIO_ACCOUNT_SID, TWILIO_AUTH_TOKEN, TWILIO_FROM_NUMBER)");
        }

        String url = "https://api.twilio.com/2010-04-01/Accounts/" + twilioAccountSid + "/Messages.json";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        String auth = twilioAccountSid + ":" + twilioAuthToken;
        headers.set("Authorization", "Basic " + Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8)));

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("To", e164Phone);
        body.add("From", twilioFromNumber);
        body.add("Body", "LiquorLux login OTP: " + otp + ". Valid for 5 minutes. Do not share.");

        ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.POST, new HttpEntity<>(body, headers), String.class);

        return response.getStatusCode().is2xxSuccessful();
    }

    /** MSG91 — popular for Indian mobile numbers (msg91.com) */
    private boolean sendViaMsg91(String e164Phone, String otp) {
        if (msg91AuthKey.isBlank()) {
            throw new IllegalStateException("MSG91 auth key missing (MSG91_AUTH_KEY)");
        }

        String mobile = e164Phone.replace("+", "");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("authkey", msg91AuthKey);

        Map<String, Object> payload = new HashMap<>();
        payload.put("mobile", mobile);
        payload.put("otp", otp);
        payload.put("otp_length", 6);
        payload.put("otp_expiry", 5);
        if (!msg91TemplateId.isBlank()) {
            payload.put("template_id", msg91TemplateId);
        }

        ResponseEntity<String> response = restTemplate.exchange(
                "https://control.msg91.com/api/v5/otp",
                HttpMethod.POST,
                new HttpEntity<>(payload, headers),
                String.class
        );

        return response.getStatusCode().is2xxSuccessful();
    }

    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 4) return "****";
        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.length() < 4) return "****";
        return "******" + digits.substring(digits.length() - 4);
    }
}
