package com.michelina.glaminventory.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.michelina.glaminventory.dto.ProductRequest;
import com.michelina.glaminventory.dto.ProductResponse;
import com.michelina.glaminventory.exception.ResourceNotFoundException;
import com.michelina.glaminventory.model.Category;
import com.michelina.glaminventory.model.Product;
import com.michelina.glaminventory.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product sampleProduct(String name, int stock) {
        Product product = new Product(name, "Glam Cosmetics", Category.LABIOS,
                new BigDecimal("189.00"), stock, "Labial mate");
        product.setId(1L);
        return product;
    }

    private ProductRequest sampleRequest() {
        return new ProductRequest("Labial Matte Rojo", "Glam Cosmetics", Category.LABIOS,
                new BigDecimal("189.00"), 25, "Labial de acabado mate");
    }

    @Test
    void create_savesProductAndReturnsResponse() {
        Product product = sampleProduct("Labial Matte Rojo", 25);
        when(productRepository.save(any(Product.class))).thenReturn(product);

        ProductResponse response = productService.create(sampleRequest());

        assertEquals("Labial Matte Rojo", response.name());
        assertEquals(25, response.stock());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void getById_unknownId_throwsNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getById(99L));
    }

    @Test
    void list_withLowStockFilter_returnsOnlyLowStockProducts() {
        when(productRepository.findAll()).thenReturn(List.of(
                sampleProduct("Labial", 2),
                sampleProduct("Base", 30)));

        List<ProductResponse> result = productService.list(null, null, true);

        assertEquals(1, result.size());
        assertEquals("Labial", result.get(0).name());
    }

    @Test
    void list_withSearch_returnsMatchingProducts() {
        when(productRepository.findAll()).thenReturn(List.of(
                sampleProduct("Labial Matte Rojo", 25),
                sampleProduct("Base Líquida", 10)));

        List<ProductResponse> result = productService.list("labial", null, null);

        assertEquals(1, result.size());
        assertTrue(result.get(0).name().toLowerCase().contains("labial"));
    }
}
