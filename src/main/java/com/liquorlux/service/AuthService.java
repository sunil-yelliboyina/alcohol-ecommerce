package com.liquorlux.service;

import com.liquorlux.dto.AuthResponse;
import com.liquorlux.dto.LoginRequest;
import com.liquorlux.dto.OtpSentResponse;
import com.liquorlux.dto.RegisterRequest;
import com.liquorlux.dto.VerifyOtpRequest;
import com.liquorlux.entity.User;
import com.liquorlux.exception.BadRequestException;
import com.liquorlux.util.PhoneUtil;
import com.liquorlux.repository.UserRepository;
import com.liquorlux.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final OtpService otpService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }
        String normalizedPhone = PhoneUtil.normalizeForStorage(request.getPhone());
        if (userRepository.existsByPhone(normalizedPhone)) {
            throw new BadRequestException("Phone number is already registered");
        }

        User user = User.builder()
                .email(request.getEmail().trim().toLowerCase())
                .phone(normalizedPhone)
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        user = userRepository.save(user);

        String token = jwtUtil.generateToken(user.getEmail());

        return buildAuthResponse(user, token);
    }

    /**
     * Step 1 of login: validate password, then send OTP to registered email & phone.
     */
    public OtpSentResponse initiateLogin(LoginRequest request) {
        String identifier = request.getIdentifier().trim();
        String phoneLookup = identifier.matches("^[0-9+\\s-]+$")
                ? PhoneUtil.normalizeForStorage(identifier)
                : identifier;

        User user = userRepository.findByEmailOrPhone(phoneLookup, phoneLookup)
                .orElseThrow(() -> new BadRequestException("Invalid email/phone or password"));

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(user.getEmail(), request.getPassword())
            );
        } catch (Exception e) {
            throw new BadRequestException("Invalid email/phone or password");
        }

        return otpService.createAndSendLoginOtp(user);
    }

    /**
     * Step 2 of login: verify OTP and issue JWT.
     */
    @Transactional
    public AuthResponse verifyLoginOtp(VerifyOtpRequest request) {
        User user = otpService.verifyLoginOtp(request.getSessionId(), request.getOtp());
        String token = jwtUtil.generateToken(user.getEmail());
        return buildAuthResponse(user, token);
    }

    public OtpSentResponse resendLoginOtp(String sessionId) {
        return otpService.resendOtp(sessionId);
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .phone(user.getPhone())
                .build();
    }
}
