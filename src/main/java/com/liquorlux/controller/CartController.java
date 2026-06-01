package com.liquorlux.controller;

import com.liquorlux.dto.CartSummaryResponse;
import com.liquorlux.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartSummaryResponse> getCart() {
        return ResponseEntity.ok(cartService.getCart());
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Integer>> getCartCount() {
        return ResponseEntity.ok(cartService.getCartCount());
    }

    @PostMapping("/add/{productId}")
    public ResponseEntity<CartSummaryResponse> addToCart(@PathVariable Long productId) {
        return ResponseEntity.ok(cartService.addToCart(productId));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<CartSummaryResponse> updateQuantity(
            @PathVariable Long productId,
            @RequestParam int quantity) {
        return ResponseEntity.ok(cartService.updateQuantity(productId, quantity));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<CartSummaryResponse> removeFromCart(@PathVariable Long productId) {
        return ResponseEntity.ok(cartService.removeFromCart(productId));
    }
}
