package com.liquorlux.service;

import com.liquorlux.dto.ProductResponse;
import com.liquorlux.entity.Category;
import com.liquorlux.entity.Product;
import com.liquorlux.exception.BadRequestException;
import com.liquorlux.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<String> getAllCategories() {
        return Arrays.stream(Category.values())
                .map(Enum::name)
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getCategoryMetaList() {
        Map<String, String> icons = Map.of(
                "BEER", "🍺", "WHISKY", "🥃", "RUM", "🍹",
                "VODKA", "🧊", "BRANDY", "🍷", "GIN", "🫒"
        );
        return Arrays.stream(Category.values()).map(cat -> {
            List<Product> products = productRepository.findByCategoryAndActiveTrue(cat);
            double minPrice = products.stream().mapToDouble(p -> p.getPrice().doubleValue()).min().orElse(0);
            return Map.<String, Object>of(
                    "key", cat.name(),
                    "label", formatDisplayName(cat) + (cat == Category.BEER ? "s" : ""),
                    "icon", icons.getOrDefault(cat.name(), "🍾"),
                    "minPrice", minPrice,
                    "productCount", products.size()
            );
        }).collect(Collectors.toList());
    }

    public Map<String, Object> getCategoryMeta() {
        Map<String, Object> meta = new LinkedHashMap<>();
        for (Category category : Category.values()) {
            long count = productRepository.findByCategoryAndActiveTrue(category).size();
            meta.put(category.name(), Map.of(
                    "displayName", formatDisplayName(category),
                    "productCount", count
            ));
        }
        return meta;
    }

    public List<ProductResponse> getAllProducts() {
        return productRepository.findByActiveTrue().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<ProductResponse> getProductsByCategory(String category) {
        Category cat = parseCategory(category);
        return productRepository.findByCategoryAndActiveTrue(cat).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .filter(Product::getActive)
                .orElseThrow(() -> new BadRequestException("Product not found"));
        return toResponse(product);
    }

    private Category parseCategory(String category) {
        try {
            return Category.valueOf(category.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid category: " + category);
        }
    }

    private String formatDisplayName(Category category) {
        String name = category.name().toLowerCase();
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .category(product.getCategory())
                .abv(product.getAbv())
                .rating(product.getRating())
                .country(product.getCountry())
                .ingredients(product.getIngredients())
                .price(product.getPrice())
                .imageUrl(product.getImageUrl())
                .active(product.getActive())
                .build();
    }
}
