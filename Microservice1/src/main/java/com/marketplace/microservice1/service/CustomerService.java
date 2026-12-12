package com.marketplace.microservice1.service;

import org.springframework.stereotype.Service;

import com.marketplace.microservice1.model.Customer;
import com.marketplace.microservice1.repository.CustomerRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/*
 * Eskim Trilles - 301434046
 * COMP303 - Sec.402 
 * Group 5 Final Project
 * Microservice1
 * December 15, 2026
 */

@Service
public class CustomerService {
	private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // Get all customers
    public Flux<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    // Get customer by ID
    public Mono<Customer> getCustomerById(String id) {
        return customerRepository.findById(id);
    }

    // Add customer
    public Mono<Customer> addCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    // Update customer
    public Mono<Customer> updateCustomer(String id, Customer customer) {
        return customerRepository.findById(id)
                .flatMap(existingCustomer -> {
                    existingCustomer.setFirstName(customer.getFirstName());
                    existingCustomer.setLastName(customer.getLastName());
                    existingCustomer.setEmail(customer.getEmail());
                    existingCustomer.setPhone(customer.getPhone());
                    existingCustomer.setShippingAddress(customer.getShippingAddress());
                    existingCustomer.setCity(customer.getCity());
                    existingCustomer.setCountry(customer.getCountry());

                    return customerRepository.save(existingCustomer);
                });
    }

    // Delete customer
    public Mono<Void> deleteCustomer(String id) {
        return customerRepository.deleteById(id);
    }
}
