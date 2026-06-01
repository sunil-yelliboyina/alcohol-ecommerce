package com.liquorlux.config;

import com.liquorlux.entity.Product;
import com.liquorlux.repository.ProductRepository;
import com.liquorlux.util.ProductImageCatalog;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Order(3)
@RequiredArgsConstructor
@Slf4j
public class ProductImageRefreshRunner implements CommandLineRunner {

    private final ProductRepository productRepository;

    @Override
    @Transactional
    public void run(String... args) {
        List<Product> products = productRepository.findAll();
        if (products.isEmpty()) return;

        for (Product product : products) {
            product.setImageUrl(ProductImageCatalog.imageFor(product.getCategory(), product.getId()));
        }
        productRepository.saveAll(products);
        log.info("Refreshed {} product images to local catalog", products.size());
    }
}
