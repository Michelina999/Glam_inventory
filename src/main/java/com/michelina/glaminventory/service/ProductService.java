package com.michelina.glaminventory.service;

import com.michelina.glaminventory.dto.ProductRequest;
import com.michelina.glaminventory.dto.ProductResponse;
import com.michelina.glaminventory.exception.ResourceNotFoundException;
import com.michelina.glaminventory.model.Category;
import com.michelina.glaminventory.model.Product;
import com.michelina.glaminventory.repository.ProductRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    /** Default stock level that counts as "low stock". */
    public static final int DEFAULT_LOW_STOCK_THRESHOLD = 5;

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductResponse> list(String search, Category category, Boolean lowStock) {
        return list(search, category, lowStock, DEFAULT_LOW_STOCK_THRESHOLD);
    }

    public List<ProductResponse> list(String search, Category category, Boolean lowStock, int lowStockThreshold) {
        return productRepository.findAll().stream()
                .filter(product -> search == null || search.isBlank()
                        || product.getName().toLowerCase().contains(search.toLowerCase())
                        || product.getBrand().toLowerCase().contains(search.toLowerCase()))
                .filter(product -> category == null || product.getCategory() == category)
                .filter(product -> lowStock == null || !lowStock
                        || product.getStock() <= lowStockThreshold)
                .map(ProductResponse::from)
                .collect(Collectors.toList());
    }

    public ProductResponse getById(Long id) {
        return ProductResponse.from(findById(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product(
                request.name(), request.brand(), request.category(),
                request.price(), request.stock(), request.description());
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findById(id);
        product.setName(request.name());
        product.setBrand(request.brand());
        product.setCategory(request.category());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setDescription(request.description());
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        Product product = findById(id);
        productRepository.delete(product);
    }

    private Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id " + id));
    }
}
