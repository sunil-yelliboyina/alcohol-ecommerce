package com.liquorlux.config;

import com.liquorlux.entity.Category;
import com.liquorlux.entity.Product;
import com.liquorlux.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Adds extra products if catalog is incomplete (runs after initial DataSeeder). */
@Component
@Order(2)
@RequiredArgsConstructor
public class ExpandedCatalogSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        List<Product> extras = List.of(
                // Extra BEER
                p("Tuborg Strong", Category.BEER, 6.5, 4.1, "Denmark", "Barley, hops", 200, "https://images.unsplash.com/photo-1607892944296-32fa3638f0cc?w=600"),
                p("Carlsberg Elephant", Category.BEER, 7.2, 4.0, "Denmark", "Barley malt, hops", 210, "https://images.unsplash.com/photo-1618885472179-5e4740f870ef?w=600"),
                p("Bira White", Category.BEER, 5.0, 4.2, "India", "Wheat, barley, hops", 190, "https://images.unsplash.com/photo-1535958636474-b021ee387b84?w=600"),
                p("Hoegaarden", Category.BEER, 4.9, 4.4, "Belgium", "Wheat, coriander, orange peel", 320, "https://images.unsplash.com/photo-1608270861620-8568d3a7fdd7?w=600"),
                // Extra WHISKY
                p("Glenfiddich 12", Category.WHISKY, 40.0, 4.6, "Scotland", "Speyside single malt", 5200, "https://images.unsplash.com/photo-1527281400683-1aae72681960?w=600"),
                p("Ballantine's Finest", Category.WHISKY, 40.0, 4.3, "Scotland", "Malt & grain blend", 1800, "https://images.unsplash.com/photo-1566557423017-983ff66f8b2d?w=600"),
                p("Amrut Fusion", Category.WHISKY, 50.0, 4.5, "India", "Indian barley, peated barley", 4200, "https://images.unsplash.com/photo-1514362545857-3bc16c4c7d7b?w=600"),
                p("Royal Challenge", Category.WHISKY, 42.8, 3.8, "India", "Grain spirit, malt", 850, "https://images.unsplash.com/photo-1569529465841-df597a6229a6?w=600"),
                // Extra RUM
                p("McDowell's No.1 Celebration", Category.RUM, 42.8, 3.9, "India", "Molasses spirit", 480, "https://images.unsplash.com/photo-1585515655851-d5f16b4f9cea?w=600"),
                p("Malibu Coconut", Category.RUM, 21.0, 4.2, "Barbados", "Caribbean rum, coconut", 1600, "https://images.unsplash.com/photo-1551024709-8f23befc6f87?w=600"),
                p("Appleton Estate 12", Category.RUM, 43.0, 4.6, "Jamaica", "Aged Jamaican rum", 2800, "https://images.unsplash.com/photo-1585515655851-d5f16b4f9cea?w=600"),
                p("Ron Zacapa 23", Category.RUM, 40.0, 4.8, "Guatemala", "Sugarcane honey, oak aged", 6500, "https://images.unsplash.com/photo-1551024709-8f23befc6f87?w=600"),
                // Extra VODKA
                p("Ketel One", Category.VODKA, 40.0, 4.4, "Netherlands", "Wheat spirit", 3200, "https://images.unsplash.com/photo-1569529465841-df597a6229a6?w=600"),
                p("Ciroc Snap Frost", Category.VODKA, 40.0, 4.3, "France", "Fine French grapes", 4800, "https://images.unsplash.com/photo-1566557423017-983ff66f8b2d?w=600"),
                p("Magic Moments", Category.VODKA, 42.8, 3.7, "India", "Grain neutral spirit", 680, "https://images.unsplash.com/photo-1527281400683-1aae72681960?w=600"),
                p("Tito's Handmade", Category.VODKA, 40.0, 4.5, "USA", "Corn, distilled 6 times", 3500, "https://images.unsplash.com/photo-1514362545857-3bc16c4c7d7b?w=600"),
                // Extra BRANDY
                p("Remy Martin VSOP", Category.BRANDY, 40.0, 4.7, "France", "Grande Champagne cognac", 6800, "https://images.unsplash.com/photo-1514362545857-3bc16c4c7d7b?w=600"),
                p("McDowell's Brandy", Category.BRANDY, 42.8, 3.8, "India", "Grape spirit", 520, "https://images.unsplash.com/photo-1585515655851-d5f16b4f9cea?w=600"),
                p("St-Rémy VSOP", Category.BRANDY, 40.0, 4.2, "France", "French grapes, oak aged", 2400, "https://images.unsplash.com/photo-1569529465841-df597a6229a6?w=600"),
                p("Torres 10", Category.BRANDY, 38.0, 4.3, "Spain", "Parellada grapes, solera aged", 2900, "https://images.unsplash.com/photo-1527281400683-1aae72681960?w=600"),
                // Extra GIN
                p("Beefeater London Dry", Category.GIN, 40.0, 4.3, "England", "Juniper, angelica, coriander", 1900, "https://images.unsplash.com/photo-1551024709-8f23befc6f87?w=600"),
                p("Roku Japanese Gin", Category.GIN, 43.0, 4.6, "Japan", "Sakura, yuzu, sencha tea", 4200, "https://images.unsplash.com/photo-1566557423017-983ff66f8b2d?w=600"),
                p("Sula Sauvignon Blanc Gin", Category.GIN, 40.0, 4.1, "India", "Juniper, grape spirit", 1600, "https://images.unsplash.com/photo-1514362545857-3bc16c4c7d7b?w=600"),
                p("Monkey 47", Category.GIN, 47.0, 4.8, "Germany", "47 botanicals, cranberry", 5500, "https://images.unsplash.com/photo-1551024709-8f23befc6f87?w=600")
        );

        for (Product product : extras) {
            if (!productRepository.existsByNameIgnoreCase(product.getName())) {
                productRepository.save(product);
            }
        }
    }

    private Product p(String name, Category cat, double abv, double rating, String country,
                        String ingredients, double price, String img) {
        return Product.builder().name(name).category(cat).abv(abv).rating(rating)
                .country(country).ingredients(ingredients).price(BigDecimal.valueOf(price))
                .imageUrl(img).active(true).build();
    }
}
