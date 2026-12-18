package com.pluralsight.northwind_traders_springboot.services;

import com.pluralsight.northwind_traders_springboot.models.Product;
import com.pluralsight.northwind_traders_springboot.repositories.ProductRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service // @Service: Tells Spring to manage this class as a bean. Without it, Spring won't know it exists.
public class ProductService {

    private final ProductRepository productRepository;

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
     * Optional<Product> get might not find anything. Instead
     * of returning null, Spring returns an Optional. It forces you to
     * handle the "not found" case explicitly.
     * @return one product with prompted id or exception message
      */
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
//                // Runtime exception gets 500 internal server error
//                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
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
     * @param id product id
     * @param updatedProduct product with new fields
     * @return updated optional product or null if not found
     */
    public Optional<Product> updateProduct(Long id, Product updatedProduct) {
        return productRepository.findById(id)

                // Calls lambda only if a Product was found
                // If the Optional is empty, the lambda is skipped and Optional.empty() is returned automatically
                        .map(existing -> {
                            if(updatedProduct.getName() != null) {
                                existing.setName(updatedProduct.getName());
                            }
                            if(updatedProduct.getCategory() != null) {
                                existing.setCategory(updatedProduct.getCategory());
                            }
                            if(updatedProduct.getPrice() != null) {
                                existing.setPrice(updatedProduct.getPrice());
                            }
                            return productRepository.save(existing);
                        });
    }

    /**
     * Find existing product by id and deletes it
     * @param id product id
     */
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    /**
     * Find products by id
     * @return list of products
     */
    public List<Product> getProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    /**
     * Find products by id
     * @return list of products
     */
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategoryIgnoreCase(category);
    }
}
