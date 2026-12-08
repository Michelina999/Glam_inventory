package com.michelina.glaminventory;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * End-to-end test of the auth + product flow with an in-memory H2 database.
 * The real app runs on PostgreSQL; H2 is test-only.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:glamtest;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "jwt.secret=glam-inventory-test-secret-0123456789abcdef",
        "app.seed-demo-data=false"
})
class GlamInventoryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullFlow_registerLoginCreateAndListProducts() throws Exception {
        // 1. Register a new user and get a token.
        MvcResult registerResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "michelina",
                                "email", "michelina@test.local",
                                "password", "secreta123"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andReturn();
        String token = objectMapper.readTree(registerResult.getResponse().getContentAsString())
                .get("token").asText();

        // 2. Without a token, products are protected.
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());

        // 3. With a token, create a product.
        mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Labial Matte Rojo",
                                "brand", "Glam Cosmetics",
                                "category", "LABIOS",
                                "price", 189.00,
                                "stock", 3,
                                "description", "Labial de acabado mate"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Labial Matte Rojo"));

        // 4. List products and the low-stock filter finds it (stock 3 <= 5).
        mockMvc.perform(get("/api/products?lowStock=true")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Labial Matte Rojo"));

        // 5. Unknown product id returns 404.
        mockMvc.perform(get("/api/products/999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());

        // 6. Login with a wrong password returns 401.
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "michelina",
                                "password", "incorrecta"))))
                .andExpect(status().isUnauthorized());

        // 7. Login with the right password returns a token.
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "michelina",
                                "password", "secreta123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }
}
