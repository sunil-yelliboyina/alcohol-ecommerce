package com.liquorlux.service;

import com.liquorlux.dto.CartItemResponse;
import com.liquorlux.dto.CartSummaryResponse;
import com.liquorlux.entity.CartItem;
import com.liquorlux.entity.Product;
import com.liquorlux.entity.User;
import com.liquorlux.exception.BadRequestException;
import com.liquorlux.repository.CartItemRepository;
import com.liquorlux.repository.ProductRepository;
import com.liquorlux.security.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final CustomUserDetailsService userDetailsService;

    public CartSummaryResponse getCart() {
        User user = getCurrentUser();
        List<CartItem> items = cartItemRepository.findByUser(user);
        return buildSummary(items);
    }

    public Map<String, Integer> getCartCount() {
        User user = getCurrentUser();
        int count = cartItemRepository.sumQuantityByUser(user);
        return Map.of("count", count);
    }

    @Transactional
    public CartSummaryResponse addToCart(Long productId) {
        User user = getCurrentUser();
        Product product = productRepository.findById(productId)
                .filter(Product::getActive)
                .orElseThrow(() -> new BadRequestException("Product not found"));

        CartItem cartItem = cartItemRepository.findByUserAndProductId(user, productId)
                .orElse(CartItem.builder()
                        .user(user)
                        .product(product)
                        .quantity(0)
                        .build());

        cartItem.setQuantity(cartItem.getQuantity() + 1);
        cartItemRepository.save(cartItem);

        return getCart();
    }

    @Transactional
    public CartSummaryResponse updateQuantity(Long productId, int quantity) {
        if (quantity < 1) {
            throw new BadRequestException("Quantity must be at least 1");
        }

        User user = getCurrentUser();
        CartItem cartItem = cartItemRepository.findByUserAndProductId(user, productId)
                .orElseThrow(() -> new BadRequestException("Cart item not found"));

        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);

        return getCart();
    }

    @Transactional
    public CartSummaryResponse removeFromCart(Long productId) {
        User user = getCurrentUser();
        CartItem cartItem = cartItemRepository.findByUserAndProductId(user, productId)
                .orElseThrow(() -> new BadRequestException("Cart item not found"));

        cartItemRepository.delete(cartItem);
        return getCart();
    }

    @Transactional
    public void clearCart(User user) {
        cartItemRepository.deleteByUser(user);
    }

    public List<CartItem> getCartItemsForUser(User user) {
        return cartItemRepository.findByUser(user);
    }

    private CartSummaryResponse buildSummary(List<CartItem> items) {
        List<CartItemResponse> responses = items.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        int itemCount = items.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();

        BigDecimal total = responses.stream()
                .map(CartItemResponse::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartSummaryResponse.builder()
                .items(responses)
                .itemCount(itemCount)
                .totalAmount(total)
                .build();
    }

    private CartItemResponse toResponse(CartItem item) {
        BigDecimal lineTotal = item.getProduct().getPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));

        return CartItemResponse.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .imageUrl(item.getProduct().getImageUrl())
                .unitPrice(item.getProduct().getPrice())
                .quantity(item.getQuantity())
                .lineTotal(lineTotal)
                .build();
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userDetailsService.loadUserEntityByEmail(email);
    }
}
