package com.liquorlux.service;

import com.liquorlux.dto.RazorpayOrderResponse;
import com.liquorlux.entity.User;
import com.liquorlux.exception.BadRequestException;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

@Service
@Slf4j
public class RazorpayService {

    @Value("${app.razorpay.enabled:false}")
    private boolean enabled;

    @Value("${app.razorpay.key-id:}")
    private String keyId;

    @Value("${app.razorpay.key-secret:}")
    private String keySecret;

    public boolean isEnabled() {
        return enabled && keyId != null && !keyId.isBlank()
                && keySecret != null && !keySecret.isBlank();
    }

    public String getKeyId() {
        return keyId;
    }

    public RazorpayOrderResponse createOrder(User user, BigDecimal totalAmount) {
        if (!isEnabled()) {
            throw new BadRequestException("Razorpay is not configured. Add RAZORPAY keys to .env or use mock payment.");
        }

        try {
            RazorpayClient client = new RazorpayClient(keyId, keySecret);
            int amountPaise = totalAmount.multiply(BigDecimal.valueOf(100))
                    .setScale(0, RoundingMode.HALF_UP).intValueExact();

            JSONObject options = new JSONObject();
            options.put("amount", amountPaise);
            options.put("currency", "INR");
            options.put("receipt", "liquorlux_" + System.currentTimeMillis());
            options.put("payment_capture", 1);

            JSONObject notes = new JSONObject();
            notes.put("userId", user.getId());
            notes.put("email", user.getEmail());
            options.put("notes", notes);

            Order order = client.orders.create(options);

            return RazorpayOrderResponse.builder()
                    .razorpayEnabled(true)
                    .razorpayKeyId(keyId)
                    .razorpayOrderId(order.get("id"))
                    .amount(totalAmount)
                    .currency("INR")
                    .customerName(user.getEmail().split("@")[0])
                    .customerEmail(user.getEmail())
                    .customerPhone(user.getPhone())
                    .build();
        } catch (RazorpayException e) {
            log.error("Razorpay order creation failed: {}", e.getMessage());
            throw new BadRequestException("Payment gateway error: " + e.getMessage());
        }
    }

    public boolean verifySignature(String orderId, String paymentId, String signature) {
        if (!isEnabled()) return false;
        try {
            String payload = orderId + "|" + paymentId;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String expected = HexFormat.of().formatHex(hash);
            return expected.equals(signature);
        } catch (Exception e) {
            log.error("Signature verification failed: {}", e.getMessage());
            return false;
        }
    }
}
