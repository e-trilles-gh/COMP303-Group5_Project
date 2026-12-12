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

import com.marketplace.microservice1.model.Seller;
import com.marketplace.microservice1.service.SellerService;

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
@RequestMapping("/api/sellers")
public class SellerController {
	
	private final SellerService sellerService;

	public SellerController(SellerService sellerService) {
        this.sellerService = sellerService;
    }
	
    // Get all sellers
    @GetMapping
    public Flux<Seller> getAllSellers() {
        return sellerService.getAllSellers();
    }

    // Get one seller by ID
    @GetMapping("/{id}")
    public Mono<Seller> getSellerById(@PathVariable String id) {
        return sellerService.getSellerById(id);
    }

    // Add a new seller
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Seller> addSeller(@Valid @RequestBody Seller seller) {
        return sellerService.addSeller(seller);
    }

    // Update an existing seller
    @PutMapping("/{id}")
    public Mono<Seller> updateSeller(@PathVariable String id,
                                     @Valid @RequestBody Seller seller) {
        return sellerService.updateSeller(id, seller);
    }

    // Delete a seller
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteSeller(@PathVariable String id) {
        return sellerService.deleteSeller(id);
    }
}
