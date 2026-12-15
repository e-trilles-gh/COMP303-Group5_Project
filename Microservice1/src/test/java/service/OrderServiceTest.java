package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import com.marketplace.microservice1.model.Customer;
import com.marketplace.microservice1.model.Order;
import com.marketplace.microservice1.model.OrderItem;
import com.marketplace.microservice1.model.Product;
import com.marketplace.microservice1.repository.CustomerRepository;
import com.marketplace.microservice1.repository.OrderRepository;
import com.marketplace.microservice1.repository.ProductRepository;
import com.marketplace.microservice1.service.OrderService;
import org.mockito.junit.jupiter.MockitoExtension;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/*
 * Eskim Trilles - 301434046
 * COMP303 - Sec.402 
 * Group 5 Final Project
 * Microservice1
 * December 15, 2026
 */

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private OrderService orderService;

    // Test getting all orders
    @Test
    void testGetAllOrders() {

        Order order1 = createOrder("101", "Customer1", "Placed", 500.00);
        Order order2 = createOrder("102", "Customer2", "Processing", 1000.00);

        List<Order> orders = Arrays.asList(order1, order2);

        when(orderRepository.findAll()).thenReturn(Flux.fromIterable(orders));

        List<Order> result = orderService.getAllOrders()
                .collectList()
                .block();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Customer1", result.get(0).getCustomerId());
        assertEquals("Customer2", result.get(1).getCustomerId());

        verify(orderRepository).findAll();
    }

    // Test getting an order by ID
    @Test
    void testGetOrderById() {

        Order order = createOrder("101", "Customer1", "Placed", 500.00);

        when(orderRepository.findById("101")).thenReturn(Mono.just(order));

        Order result = orderService.getOrderById("101").block();

        assertNotNull(result);
        assertEquals("101", result.getId());
        assertEquals("Customer1", result.getCustomerId());
        assertEquals("Placed", result.getStatus());

        verify(orderRepository).findById("101");
    }

    // Test getting orders by customer ID
    @Test
    void testGetOrdersByCustomer() {

        Order order1 = createOrder("101", "Customer1", "Placed", 500.00);
        Order order2 = createOrder("102", "Customer2", "Processing", 1000.00);
        Order order3 = createOrder("103", "Customer1", "Shipped", 750.00);

        when(orderRepository.findAll()).thenReturn(
                Flux.just(order1, order2, order3));

        List<Order> result = orderService.getOrdersByCustomer("Customer1")
                .collectList()
                .block();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Customer1", result.get(0).getCustomerId());
        assertEquals("Customer1", result.get(1).getCustomerId());

        verify(orderRepository).findAll();
    }

    // Test placing a new order
    @Test
    void testPlaceOrder() {

        Customer customer = new Customer();
        customer.setId("Customer1");

        Product product = new Product();
        product.setId("Product1");
        product.setProductName("Keyboard");
        product.setPrice(500.00);
        product.setQuantityAvailable(10);

        OrderItem item = new OrderItem();
        item.setProductId("Product1");
        item.setQuantity(2);

        Order order = new Order();
        order.setCustomerId("Customer1");
        order.setPurchasedProducts(Arrays.asList(item));
        order.setShippingAddress("Manila");

        when(customerRepository.findById("Customer1"))
                .thenReturn(Mono.just(customer));

        when(productRepository.findById("Product1"))
                .thenReturn(Mono.just(product));

        when(productRepository.save(product))
                .thenReturn(Mono.just(product));

        when(orderRepository.save(order))
                .thenReturn(Mono.just(order));

        Order result = orderService.placeOrder(order).block();

        assertNotNull(result);
        assertEquals("Customer1", result.getCustomerId());
        assertEquals(1000.00, result.getTotalAmount(), 0.001);
        assertEquals("Placed", result.getStatus());

        // Check if the product stock was reduced
        assertEquals(8, product.getQuantityAvailable());

        // Check if the unit price was saved
        assertEquals(500.00, item.getUnitPrice(), 0.001);

        verify(customerRepository).findById("Customer1");
        verify(productRepository).findById("Product1");
        verify(productRepository).save(product);
        verify(orderRepository).save(order);
    }

    // Test updating order status
    @Test
    void testUpdateOrderStatus() {

        Order order = createOrder("101", "Customer1", "Placed", 500.00);

        when(orderRepository.findById("101")).thenReturn(Mono.just(order));
        when(orderRepository.save(order)).thenReturn(Mono.just(order));

        Order result = orderService.updateOrderStatus("101", "Shipped").block();

        assertNotNull(result);
        assertEquals("101", result.getId());
        assertEquals("Shipped", result.getStatus());

        verify(orderRepository).findById("101");
        verify(orderRepository).save(order);
    }

    // Test cancelling an order and restoring product stock
    @Test
    void testCancelOrder() {

        OrderItem item = new OrderItem();
        item.setProductId("Product1");
        item.setQuantity(2);
        item.setUnitPrice(500.00);

        Order order = new Order();
        order.setId("101");
        order.setCustomerId("Customer1");
        order.setPurchasedProducts(Arrays.asList(item));
        order.setStatus("Placed");

        Product product = new Product();
        product.setId("Product1");
        product.setProductName("Keyboard");
        product.setPrice(500.00);
        product.setQuantityAvailable(8);

        when(orderRepository.findById("101")).thenReturn(Mono.just(order));

        when(productRepository.findById("Product1"))
                .thenReturn(Mono.just(product));

        when(productRepository.save(product))
                .thenReturn(Mono.just(product));

        when(orderRepository.save(order))
                .thenReturn(Mono.just(order));

        Order result = orderService.cancelOrder("101").block();

        assertNotNull(result);
        assertEquals("Cancelled", result.getStatus());

        // Check if the product stock was restored
        assertEquals(10, product.getQuantityAvailable());

        verify(orderRepository).findById("101");
        verify(productRepository).findById("Product1");
        verify(productRepository).save(product);
        verify(orderRepository).save(order);
    }

    // Test deleting an order
    @Test
    void testDeleteOrder() {

        when(orderRepository.deleteById("101")).thenReturn(Mono.empty());

        orderService.deleteOrder("101").block();

        verify(orderRepository).deleteById("101");
    }

    // Helper method for creating sample orders
    private Order createOrder(String id, String customerId,
            String status, double totalAmount) {

        Order order = new Order();

        order.setId(id);
        order.setCustomerId(customerId);
        order.setStatus(status);
        order.setTotalAmount(totalAmount);

        return order;
    }
}