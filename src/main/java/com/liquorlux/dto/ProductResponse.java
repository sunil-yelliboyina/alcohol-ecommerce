package com.liquorlux.dto;

import com.liquorlux.entity.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {

    private Long id;
    private String name;
    private Category category;
    private Double abv;
    private Double rating;
    private String country;
    private String ingredients;
    private BigDecimal price;
    private String imageUrl;
    private Boolean active;
}
