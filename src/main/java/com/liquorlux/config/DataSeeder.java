package com.liquorlux.config;

import com.liquorlux.entity.Category;
import com.liquorlux.entity.Product;
import com.liquorlux.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }

        List<Product> products = List.of(
                // BEER (4)
                buildProduct("Kingfisher Premium Lager", Category.BEER, 4.8, 4.2, "India",
                        "Barley malt, hops, rice, water",
                        new BigDecimal("180.00"),
                        "https://images.unsplash.com/photo-1608270586620-248524c67de9?w=400"),
                buildProduct("Budweiser Magnum", Category.BEER, 5.0, 4.0, "USA",
                        "Barley malt, rice, hops, yeast",
                        new BigDecimal("220.00"),
                        "https://images.unsplash.com/photo-1535958636474-b021ee887b13?w=400"),
                buildProduct("Corona Extra", Category.BEER, 4.5, 4.3, "Mexico",
                        "Barley malt, corn, hops",
                        new BigDecimal("250.00"),
                        "https://images.unsplash.com/photo-1618885472179-5e474019f2a9?w=400"),
                buildProduct("Heineken Lager", Category.BEER, 5.0, 4.1, "Netherlands",
                        "Barley malt, hops, water",
                        new BigDecimal("280.00"),
                        "https://images.unsplash.com/photo-1571613314887-6f8d5cbf7ef7?w=400"),

                // WHISKY (4)
                buildProduct("Johnnie Walker Black Label", Category.WHISKY, 40.0, 4.7, "Scotland",
                        "Blended grain and malt whiskies",
                        new BigDecimal("3200.00"),
                        "https://images.unsplash.com/photo-1527281800-9a85b6457811?w=400"),
                buildProduct("Jack Daniel's Old No. 7", Category.WHISKY, 40.0, 4.5, "USA",
                        "Corn, rye, barley malt",
                        new BigDecimal("2800.00"),
                        "https://images.unsplash.com/photo-1569529465841-df5abc6400bd?w=400"),
                buildProduct("Jameson Irish Whiskey", Category.WHISKY, 40.0, 4.4, "Ireland",
                        "Barley, corn, malted barley",
                        new BigDecimal("2600.00"),
                        "https://images.unsplash.com/photo-1566417713940-7f1e4e4a5f6c?w=400"),
                buildProduct("Chivas Regal 12 Year", Category.WHISKY, 40.0, 4.6, "Scotland",
                        "Speyside and Strathisla single malts",
                        new BigDecimal("4500.00"),
                        "https://images.unsplash.com/photo-1618885472179-5e474019f2a9?w=400"),

                // RUM (4)
                buildProduct("Bacardi Superior White", Category.RUM, 37.5, 4.0, "Puerto Rico",
                        "Molasses, yeast, water",
                        new BigDecimal("1200.00"),
                        "https://images.unsplash.com/photo-1582106240345-d4a3760f5a67?w=400"),
                buildProduct("Old Monk Dark Rum", Category.RUM, 42.8, 4.3, "India",
                        "Molasses, caramel, spices",
                        new BigDecimal("650.00"),
                        "https://images.unsplash.com/photo-1569529465841-df5abc6400bd?w=400"),
                buildProduct("Captain Morgan Spiced", Category.RUM, 35.0, 4.1, "Jamaica",
                        "Caribbean rum, spices, vanilla",
                        new BigDecimal("1400.00"),
                        "https://images.unsplash.com/photo-1514362545857-3bc16c4c7d1b?w=400"),
                buildProduct("Havana Club 7 Year", Category.RUM, 40.0, 4.5, "Cuba",
                        "Aged Cuban rum, molasses",
                        new BigDecimal("2200.00"),
                        "https://images.unsplash.com/photo-1566417713940-7f1e4e4a5f6c?w=400"),

                // VODKA (4)
                buildProduct("Absolut Blue", Category.VODKA, 40.0, 4.2, "Sweden",
                        "Winter wheat, water",
                        new BigDecimal("1800.00"),
                        "https://images.unsplash.com/photo-1569529465841-df5abc6400bd?w=400"),
                buildProduct("Smirnoff No. 21", Category.VODKA, 37.5, 4.0, "Russia",
                        "Grain spirit, water",
                        new BigDecimal("1200.00"),
                        "https://images.unsplash.com/photo-1566417713940-7f1e4e4a5f6c?w=400"),
                buildProduct("Grey Goose", Category.VODKA, 40.0, 4.6, "France",
                        "Soft winter wheat, limestone water",
                        new BigDecimal("4500.00"),
                        "https://images.unsplash.com/photo-1527281800-9a85b6457811?w=400"),
                buildProduct("Belvedere Pure", Category.VODKA, 40.0, 4.5, "Poland",
                        "Dankowskie rye, purified water",
                        new BigDecimal("4200.00"),
                        "https://images.unsplash.com/photo-1582106240345-d4a3760f5a67?w=400"),

                // BRANDY (4)
                buildProduct("Hennessy VS", Category.BRANDY, 40.0, 4.5, "France",
                        "Ugni Blanc grapes, oak aging",
                        new BigDecimal("5500.00"),
                        "https://images.unsplash.com/photo-1569529465841-df5abc6400bd?w=400"),
                buildProduct("Courvoisier VSOP", Category.BRANDY, 40.0, 4.4, "France",
                        "Grande Champagne and Petite Champagne",
                        new BigDecimal("4800.00"),
                        "https://images.unsplash.com/photo-1527281800-9a85b6457811?w=400"),
                buildProduct("Mansion House Brandy", Category.BRANDY, 42.8, 3.9, "India",
                        "Grape spirit, caramel, oak extract",
                        new BigDecimal("550.00"),
                        "https://images.unsplash.com/photo-1566417713940-7f1e4e4a5f6c?w=400"),
                buildProduct("Metaxa 7 Star", Category.BRANDY, 40.0, 4.3, "Greece",
                        "Muscat wine, aged brandy, botanicals",
                        new BigDecimal("3200.00"),
                        "https://images.unsplash.com/photo-1582106240345-d4a3760f5a67?w=400"),

                // GIN (4)
                buildProduct("Bombay Sapphire", Category.GIN, 40.0, 4.4, "England",
                        "Juniper, coriander, angelica, lemon peel",
                        new BigDecimal("2400.00"),
                        "https://images.unsplash.com/photo-1514362545857-3bc16c4c7d1b?w=400"),
                buildProduct("Tanqueray London Dry", Category.GIN, 43.1, 4.5, "England",
                        "Juniper, coriander, angelica root",
                        new BigDecimal("2600.00"),
                        "https://images.unsplash.com/photo-1569529465841-df5abc6400bd?w=400"),
                buildProduct("Hendrick's Gin", Category.GIN, 41.4, 4.7, "Scotland",
                        "Juniper, cucumber, rose petals",
                        new BigDecimal("3800.00"),
                        "https://images.unsplash.com/photo-1527281800-9a85b6457811?w=400"),
                buildProduct("Greater Than Gin", Category.GIN, 43.0, 4.2, "India",
                        "Juniper, coriander, fennel, chamomile",
                        new BigDecimal("1800.00"),
                        "https://images.unsplash.com/photo-1566417713940-7f1e4e4a5f6c?w=400")
        );

        productRepository.saveAll(products);
    }

    private Product buildProduct(String name, Category category, Double abv, Double rating,
                                 String country, String ingredients, BigDecimal price, String imageUrl) {
        return Product.builder()
                .name(name)
                .category(category)
                .abv(abv)
                .rating(rating)
                .country(country)
                .ingredients(ingredients)
                .price(price)
                .imageUrl(imageUrl)
                .active(true)
                .build();
    }
}
