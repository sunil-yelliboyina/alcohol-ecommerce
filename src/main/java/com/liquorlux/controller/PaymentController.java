package com.liquorlux.controller;

import com.liquorlux.dto.PaymentRequest;
import com.liquorlux.dto.PaymentResponse;
import com.liquorlux.dto.RazorpayOrderResponse;
import com.liquorlux.dto.RazorpayVerifyRequest;
import com.liquorlux.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getPaymentConfig() {
        return ResponseEntity.ok(Map.of(
                "razorpayEnabled", paymentService.isRazorpayEnabled(),
                "razorpayKeyId", paymentService.isRazorpayEnabled() ? paymentService.getRazorpayKeyId() : ""
        ));
    }

    @PostMapping("/razorpay/create-order")
    public ResponseEntity<RazorpayOrderResponse> createRazorpayOrder() {
        return ResponseEntity.ok(paymentService.createRazorpayOrder());
    }

    @PostMapping("/razorpay/verify")
    public ResponseEntity<PaymentResponse> verifyRazorpay(@Valid @RequestBody RazorpayVerifyRequest request) {
        return ResponseEntity.ok(paymentService.verifyRazorpayPayment(request));
    }

    /** Mock payment fallback when Razorpay not configured */
    @PostMapping("/checkout")
    public ResponseEntity<PaymentResponse> checkout(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.checkout(request));
    }
}
