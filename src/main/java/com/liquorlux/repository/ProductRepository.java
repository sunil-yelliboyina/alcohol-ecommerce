package com.liquorlux.repository;

import com.liquorlux.entity.Category;
import com.liquorlux.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrue();

    List<Product> findByCategoryAndActiveTrue(Category category);

    boolean existsByNameIgnoreCase(String name);
}
