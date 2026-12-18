package com.pluralsight.northwind_traders_springboot.controllers;

import com.pluralsight.northwind_traders_springboot.models.Product;
import com.pluralsight.northwind_traders_springboot.services.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

// @RestController: This annotation does two things in one. First,
// this class handles HTTP requests, and second, every method returns
// data directly (as JSON), not a web page.
@RestController
@RequestMapping("api/products")
public class ProductController {

    // Access to service
    private ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Get all products
     * Inherits /api/products from the class
     * @return list of products
     */
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts(){
        return ResponseEntity.ok(productService.getAllProducts());
    }

    /**
     * Get a product by id
     * ResponseEntity gives us control over the HTTP status code.
     * Found the session? Return 200 OK. Didn't find it? Return 404 Not Found.
     * This is where that Optional from the service pays off
     * @PathVariable extracts {id} from the URL. A request to /api/products/5 sets id to 5.
     * @return product or 404 not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id){
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get products by name
     * @return list of products
     */
    @GetMapping("/name/{name}")
    public List<Product> getProductsByName(@PathVariable String name){
        return productService.getProductsByName(name);
    }

    /**
     * Get products by category
     * @return list of products
     */
    @GetMapping("/category/{category}")
    public List<Product> getProductsByCategory(@PathVariable String category){
        return productService.getProductsByCategory(category);
    }

    /**
     * Add a new product
     * @RequestBody takes the JSON from the request body and converts it
     * into a Product object. The client sends JSON, the method receives a
     * Java object. Spring handles the conversion
     * @return saved product
     */
    @PostMapping
    public Product addNewProduct(@RequestBody Product product) {
        return productService.addNewProduct(product);
    }

    /**
     * Delete a product
     * @PathVariable product id
     * @return 204 no content
     *      * 204 No Content is the standard response for a successful delete. The
     *      * resource is gone, there's nothing to return
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id){
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Update existing product
     * @param id product id
     * @param product existing product
     * @return updated product or 404 not found
     */
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @RequestBody Product product) {

        return productService.updateProduct(id, product)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}
