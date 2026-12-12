package com.marketplace.microservice1.service;

import org.springframework.stereotype.Service;

import com.marketplace.microservice1.model.Order;
import com.marketplace.microservice1.repository.OrderRepository;
import com.marketplace.microservice1.repository.ProductRepository;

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
public class OrderService {
	private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    // Get all orders
    public Flux<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Get order by ID
    public Mono<Order> getOrderById(String id) {
        return orderRepository.findById(id);
    }

    // Get orders by customer ID
    public Flux<Order> getOrdersByCustomer(String customerId) {
        return orderRepository.findAll()
                .filter(order -> order.getCustomerId().equals(customerId));
    }

    // Place a new order
    public Mono<Order> placeOrder(Order order) {

        return Flux.fromIterable(order.getPurchasedProducts())
                .flatMap(item ->
                    productRepository.findById(item.getProductId())
                        .switchIfEmpty(Mono.error(
                            new RuntimeException("Product not found: " + item.getProductId())
                        ))
                        .flatMap(product -> {
                            if (product.getQuantityAvailable() < item.getQuantity()) {
                                return Mono.error(new RuntimeException(
                                    "Insufficient stock for: " + product.getProductName()
                                ));
                            }

                            item.setUnitPrice(product.getPrice());

                            product.setQuantityAvailable(
                                product.getQuantityAvailable() - item.getQuantity()
                            );

                            return productRepository.save(product)
                                    .thenReturn(item);
                        })
                )
                .collectList()
                .flatMap(items -> {
                    double total = items.stream()
                            .mapToDouble(item ->
                                item.getUnitPrice() * item.getQuantity()
                            )
                            .sum();

                    order.setTotalAmount(total);
                    order.setOrderDate(java.time.LocalDateTime.now());
                    order.setStatus("Placed");

                    return orderRepository.save(order);
                });
    }

    // Update order status
    public Mono<Order> updateOrderStatus(String id, String status) {
        return orderRepository.findById(id)
                .flatMap(order -> {
                    order.setStatus(status);
                    return orderRepository.save(order);
                });
    }

    // Cancel an order
    public Mono<Order> cancelOrder(String id) {
        return orderRepository.findById(id)
                .flatMap(order -> {
                    order.setStatus("Cancelled");
                    return orderRepository.save(order);
                });
    }

    // Delete order
    public Mono<Void> deleteOrder(String id) {
        return orderRepository.deleteById(id);
    }
}
