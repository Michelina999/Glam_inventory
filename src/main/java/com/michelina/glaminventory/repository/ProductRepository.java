package com.michelina.glaminventory.repository;

import com.michelina.glaminventory.model.Category;
import com.michelina.glaminventory.model.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByNameContainingIgnoreCase(String name);

    List<Product> findByCategory(Category category);

    List<Product> findByStockLessThanEqual(int stock);
}
