package com.liquorlux.service;

import com.liquorlux.dto.PaymentRequest;
import com.liquorlux.dto.PaymentResponse;
import com.liquorlux.dto.RazorpayOrderResponse;
import com.liquorlux.dto.RazorpayVerifyRequest;
import com.liquorlux.entity.*;
import com.liquorlux.exception.BadRequestException;
import com.liquorlux.repository.OrderRepository;
import com.liquorlux.security.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final CartService cartService;
    private final OrderRepository orderRepository;
    private final CustomUserDetailsService userDetailsService;
    private final RazorpayService razorpayService;

    public RazorpayOrderResponse createRazorpayOrder() {
        User user = getCurrentUser();
        BigDecimal total = getCartTotal(user);
        if (total.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Cart is empty");
        }
        return razorpayService.createOrder(user, total);
    }

    @Transactional
    public PaymentResponse verifyRazorpayPayment(RazorpayVerifyRequest request) {
        User user = getCurrentUser();

        if (!razorpayService.verifySignature(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature())) {
            throw new BadRequestException("Payment verification failed. Invalid signature.");
        }

        List<CartItem> cartItems = cartService.getCartItemsForUser(user);
        if (cartItems.isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        BigDecimal totalAmount = cartItems.stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        PaymentMethod method = parsePaymentMethod(request.getPaymentMethod());

        Order order = Order.builder()
                .user(user)
                .totalAmount(totalAmount)
                .paymentMethod(method)
                .status(OrderStatus.PAID)
                .transactionId(request.getRazorpayPaymentId())
                .build();

        order = orderRepository.save(order);
        cartService.clearCart(user);

        return PaymentResponse.builder()
                .orderId(order.getId())
                .totalAmount(order.getTotalAmount())
                .paymentMethod(order.getPaymentMethod())
                .status(order.getStatus())
                .transactionId(order.getTransactionId())
                .message("Payment successful! Order confirmed.")
                .createdAt(order.getCreatedAt())
                .build();
    }

    @Transactional
    public PaymentResponse checkout(PaymentRequest request) {
        User user = getCurrentUser();
        List<CartItem> cartItems = cartService.getCartItemsForUser(user);

        if (cartItems.isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        BigDecimal totalAmount = cartItems.stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        PaymentMethod method = request.getPaymentMethod();
        String transactionId = processMockPayment(method);

        Order order = Order.builder()
                .user(user)
                .totalAmount(totalAmount)
                .paymentMethod(method)
                .status(OrderStatus.PAID)
                .transactionId(transactionId)
                .build();

        order = orderRepository.save(order);
        cartService.clearCart(user);

        return PaymentResponse.builder()
                .orderId(order.getId())
                .totalAmount(order.getTotalAmount())
                .paymentMethod(order.getPaymentMethod())
                .status(order.getStatus())
                .transactionId(order.getTransactionId())
                .message("Payment successful via " + method.name())
                .createdAt(order.getCreatedAt())
                .build();
    }

    public boolean isRazorpayEnabled() {
        return razorpayService.isEnabled();
    }

    public String getRazorpayKeyId() {
        return razorpayService.getKeyId();
    }

    private BigDecimal getCartTotal(User user) {
        return cartService.getCartItemsForUser(user).stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private PaymentMethod parsePaymentMethod(String method) {
        if (method == null) return PaymentMethod.UPI;
        return switch (method.toUpperCase()) {
            case "NETBANKING", "NET_BANKING" -> PaymentMethod.NET_BANKING;
            case "CARD", "CREDIT_DEBIT_CARD" -> PaymentMethod.CREDIT_DEBIT_CARD;
            default -> PaymentMethod.UPI;
        };
    }

    private String processMockPayment(PaymentMethod method) {
        return switch (method) {
            case UPI -> "UPI-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
            case NET_BANKING -> "NB-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
            case CREDIT_DEBIT_CARD -> "CARD-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        };
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userDetailsService.loadUserEntityByEmail(email);
    }
}
