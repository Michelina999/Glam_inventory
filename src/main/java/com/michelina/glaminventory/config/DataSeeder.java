package com.michelina.glaminventory.config;

import com.michelina.glaminventory.model.Category;
import com.michelina.glaminventory.model.Product;
import com.michelina.glaminventory.model.Role;
import com.michelina.glaminventory.model.User;
import com.michelina.glaminventory.repository.ProductRepository;
import com.michelina.glaminventory.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Demo seed data. Runs only when {@code app.seed-demo-data} is true
 * (default: true, disable with SEED_DEMO_DATA=false).
 *
 * <p>Demo admin account — change or disable it before any real use:
 * username {@code admin}, password {@code admin123}.</p>
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedDemoData;

    public DataSeeder(UserRepository userRepository, ProductRepository productRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${app.seed-demo-data:true}") boolean seedDemoData) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedDemoData = seedDemoData;
    }

    @Override
    public void run(String... args) {
        if (!seedDemoData) {
            return;
        }
        if (userRepository.count() == 0) {
            userRepository.save(new User(
                    "admin", "admin@glaminventory.local",
                    passwordEncoder.encode("admin123"), Role.ADMIN));
        }
        if (productRepository.count() == 0) {
            List<Product> products = List.of(
                    new Product("Labial Matte Rojo", "Glam Cosmetics", Category.LABIOS,
                            new BigDecimal("189.00"), 25, "Labial de acabado mate, larga duración."),
                    new Product("Paleta de Sombras Nude", "Glam Cosmetics", Category.OJOS,
                            new BigDecimal("349.00"), 12, "Paleta con 12 tonos neutros."),
                    new Product("Base Líquida Natural", "Glam Cosmetics", Category.ROSTRO,
                            new BigDecimal("299.00"), 4, "Base líquida de cobertura media."),
                    new Product("Rímel Volumen Total", "Glam Cosmetics", Category.OJOS,
                            new BigDecimal("159.00"), 30, "Rímel para volumen y longitud."),
                    new Product("Esmalte Rosa Pastel", "Glam Cosmetics", Category.UNAS,
                            new BigDecimal("89.00"), 2, "Esmalte de secado rápido.")
            );
            productRepository.saveAll(products);
        }
    }
}
