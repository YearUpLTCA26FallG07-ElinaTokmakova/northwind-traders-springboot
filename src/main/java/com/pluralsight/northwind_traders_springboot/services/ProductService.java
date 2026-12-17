package com.pluralsight.northwind_traders_springboot.services;

import com.pluralsight.northwind_traders_springboot.models.Product;
import com.pluralsight.northwind_traders_springboot.repositories.ProductRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {
    private ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Gets all products from database
     * @return list of products
     */
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * Finds product by id
     * Throws exception with a message if id is not found
     * @return one product with prompted id
      */
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    /**
     * Adds new product to database
     * @return added product
     */
    public Product addNewProduct(Product product) {
        return productRepository.save(product);
    }

    /**
     * Finds existing product by id and updates other fields
     * @return updated product
     */
    public Product updateProduct(Long id, Product updatedProduct) {
        Product existing = getProductById(id);

            existing.setName(updatedProduct.getName());
            existing.setCategory(updatedProduct.getCategory());
            existing.setPrice(updatedProduct.getPrice());

            return productRepository.save(existing);
    }

    /**
     * Finds existing product by id and deletes it
     * @param id
     */
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}
