package com.liquorlux.controller;

import com.liquorlux.dto.AuthResponse;
import com.liquorlux.dto.LoginRequest;
import com.liquorlux.dto.OtpSentResponse;
import com.liquorlux.dto.RegisterRequest;
import com.liquorlux.dto.ResendOtpRequest;
import com.liquorlux.dto.VerifyOtpRequest;
import com.liquorlux.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    /** Step 1: validate credentials and send OTP to email + phone */
    @PostMapping("/login/send-otp")
    public ResponseEntity<OtpSentResponse> sendLoginOtp(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.initiateLogin(request));
    }

    /** Step 2: verify OTP and complete login */
    @PostMapping("/login/verify-otp")
    public ResponseEntity<AuthResponse> verifyLoginOtp(@Valid @RequestBody VerifyOtpRequest request) {
        return ResponseEntity.ok(authService.verifyLoginOtp(request));
    }

    @PostMapping("/login/resend-otp")
    public ResponseEntity<OtpSentResponse> resendLoginOtp(@Valid @RequestBody ResendOtpRequest request) {
        return ResponseEntity.ok(authService.resendLoginOtp(request.getSessionId()));
    }
}
