package com.liquorlux.util;



import com.liquorlux.entity.Category;



public final class ProductImageCatalog {



    private ProductImageCatalog() {}



    /** Local real product photos (royalty-free, bundled with app) */

    public static String imageFor(Category category, long productId) {

        String slug = category.name().toLowerCase();

        int variant = (int) ((productId % 4) + 1);

        return "/images/products/" + slug + "-" + variant + ".jpg";

    }



    public static String fallbackFor(Category category) {

        return "/images/products/" + category.name().toLowerCase() + "-1.jpg";

    }

}


