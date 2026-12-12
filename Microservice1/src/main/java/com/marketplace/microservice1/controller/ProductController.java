package com.marketplace.microservice1.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.marketplace.microservice1.model.Product;
import com.marketplace.microservice1.service.ProductService;
//import com.marketplace.microservice1.service.SellerService;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/*
 * Eskim Trilles - 301434046
 * COMP303 - Sec.402 
 * Group 5 Final Project
 * Microservice1
 * December 15, 2026
 */

@RestController
@RequestMapping("/api/products")
public class ProductController {
	private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Get all products
    @GetMapping
    public Flux<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    // Get one product by ID
    @GetMapping("/{id}")
    public Mono<Product> getProductById(@PathVariable String id) {
        return productService.getProductById(id);
    }

    // Get products from a specific seller
    @GetMapping("/seller/{sellerId}")
    public Flux<Product> getProductsBySeller(@PathVariable String sellerId) {
        return productService.getProductsBySeller(sellerId);
    }

    // Add a new product
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Product> addProduct(@Valid @RequestBody Product product) {
        return productService.addProduct(product);
    }

    // Update a product
    @PutMapping("/{id}")
    public Mono<Product> updateProduct(@PathVariable String id,
                                       @Valid @RequestBody Product product) {
        return productService.updateProduct(id, product);
    }

    // Delete a product
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteProduct(@PathVariable String id) {
        return productService.deleteProduct(id);
    }
}
