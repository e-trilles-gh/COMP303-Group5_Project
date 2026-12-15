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
import com.marketplace.microservice1.repository.CustomerRepository;
import com.marketplace.microservice1.service.CustomerService;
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
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    // Test getting all customers
    @Test
    void testGetAllCustomers() {

        Customer customer1 = createCustomer("101", "John", "Smith",
                "john@email.com", "09123456789",
                "Manila", "Manila", "Philippines");

        Customer customer2 = createCustomer("102", "Mary", "Jane",
                "mary@email.com", "09987654321",
                "Quezon City", "Quezon City", "Philippines");

        List<Customer> customers = Arrays.asList(customer1, customer2);

        when(customerRepository.findAll()).thenReturn(Flux.fromIterable(customers));

        List<Customer> result = customerService.getAllCustomers()
                .collectList()
                .block();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John", result.get(0).getFirstName());
        assertEquals("Mary", result.get(1).getFirstName());

        verify(customerRepository).findAll();
    }

    // Test getting a customer by ID
    @Test
    void testGetCustomerById() {

        Customer customer = createCustomer("101", "John", "Smith",
                "john@email.com", "09123456789",
                "Manila", "Manila", "Philippines");

        when(customerRepository.findById("101")).thenReturn(Mono.just(customer));

        Customer result = customerService.getCustomerById("101").block();

        assertNotNull(result);
        assertEquals("101", result.getId());
        assertEquals("John", result.getFirstName());
        assertEquals("Smith", result.getLastName());
        assertEquals("john@email.com", result.getEmail());

        verify(customerRepository).findById("101");
    }

    // Test adding a customer
    @Test
    void testAddCustomer() {

        Customer customer = createCustomer("103", "David", "Brown",
                "david@email.com", "09111222333",
                "Cebu City", "Cebu", "Philippines");

        when(customerRepository.save(customer)).thenReturn(Mono.just(customer));

        Customer result = customerService.addCustomer(customer).block();

        assertNotNull(result);
        assertEquals("103", result.getId());
        assertEquals("David", result.getFirstName());
        assertEquals("Brown", result.getLastName());
        assertEquals("david@email.com", result.getEmail());

        verify(customerRepository).save(customer);
    }

    // Test updating a customer
    @Test
    void testUpdateCustomer() {

        Customer existingCustomer = createCustomer("101", "John", "Smith",
                "john@email.com", "09123456789",
                "Manila", "Manila", "Philippines");

        Customer updatedCustomer = createCustomer("101", "John", "Doe",
                "johndoe@email.com", "09999999999",
                "Makati", "Makati", "Philippines");

        when(customerRepository.findById("101"))
                .thenReturn(Mono.just(existingCustomer));

        when(customerRepository.save(existingCustomer))
                .thenReturn(Mono.just(existingCustomer));

        Customer result = customerService.updateCustomer("101", updatedCustomer)
                .block();

        assertNotNull(result);
        assertEquals("101", result.getId());
        assertEquals("John", result.getFirstName());
        assertEquals("Doe", result.getLastName());
        assertEquals("johndoe@email.com", result.getEmail());
        assertEquals("09999999999", result.getPhone());
        assertEquals("Makati", result.getShippingAddress());
        assertEquals("Makati", result.getCity());
        assertEquals("Philippines", result.getCountry());

        verify(customerRepository).findById("101");
        verify(customerRepository).save(existingCustomer);
    }

    // Test deleting a customer
    @Test
    void testDeleteCustomer() {

        when(customerRepository.deleteById("101")).thenReturn(Mono.empty());

        customerService.deleteCustomer("101").block();

        verify(customerRepository).deleteById("101");
    }

    // Helper method for creating sample customers
    private Customer createCustomer(String id, String firstName,
            String lastName, String email, String phone,
            String shippingAddress, String city, String country) {

        Customer customer = new Customer();

        customer.setId(id);
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setEmail(email);
        customer.setPhone(phone);
        customer.setShippingAddress(shippingAddress);
        customer.setCity(city);
        customer.setCountry(country);

        return customer;
    }
}
