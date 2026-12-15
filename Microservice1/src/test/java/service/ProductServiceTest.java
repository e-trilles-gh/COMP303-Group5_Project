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

import com.marketplace.microservice1.model.Product;
import com.marketplace.microservice1.repository.ProductRepository;
import com.marketplace.microservice1.service.ProductService;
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
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    // Test getting all products
    @Test
    void testGetAllProducts() {

        Product product1 = createProduct("101", "Laptop", "Electronics",
                25000.00, 5, "Seller1", "Available");

        Product product2 = createProduct("102", "Phone", "Electronics",
                15000.00, 10, "Seller2", "Available");

        List<Product> products = Arrays.asList(product1, product2);

        when(productRepository.findAll()).thenReturn(Flux.fromIterable(products));

        List<Product> result = productService.getAllProducts().collectList().block();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Laptop", result.get(0).getProductName());
        assertEquals("Phone", result.get(1).getProductName());

        verify(productRepository).findAll();
    }

    // Test getting a product by ID
    @Test
    void testGetProductById() {

        Product product = createProduct("101", "Laptop", "Electronics",
                25000.00, 5, "Seller1", "Available");

        when(productRepository.findById("101")).thenReturn(Mono.just(product));

        Product result = productService.getProductById("101").block();

        assertNotNull(result);
        assertEquals("101", result.getId());
        assertEquals("Laptop", result.getProductName());
        assertEquals(25000.00, result.getPrice());

        verify(productRepository).findById("101");
    }

    // Test getting products by seller ID
    @Test
    void testGetProductsBySeller() {

        Product product1 = createProduct("101", "Laptop", "Electronics",
                25000.00, 5, "Seller1", "Available");

        Product product2 = createProduct("102", "Phone", "Electronics",
                15000.00, 10, "Seller2", "Available");

        Product product3 = createProduct("103", "Tablet", "Electronics",
                12000.00, 3, "Seller1", "Available");

        when(productRepository.findAll()).thenReturn(
                Flux.just(product1, product2, product3));

        List<Product> result = productService
                .getProductsBySeller("Seller1")
                .collectList()
                .block();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Laptop", result.get(0).getProductName());
        assertEquals("Tablet", result.get(1).getProductName());

        verify(productRepository).findAll();
    }

    // Test adding a product
    @Test
    void testAddProduct() {

        Product product = createProduct("103", "Keyboard", "Accessories",
                1500.00, 20, "Seller1", "Available");

        when(productRepository.save(product)).thenReturn(Mono.just(product));

        Product result = productService.addProduct(product).block();

        assertNotNull(result);
        assertEquals("103", result.getId());
        assertEquals("Keyboard", result.getProductName());
        assertEquals(1500.00, result.getPrice());

        verify(productRepository).save(product);
    }

    // Test updating a product
    @Test
    void testUpdateProduct() {

        Product existingProduct = createProduct("101", "Laptop", "Electronics",
                25000.00, 5, "Seller1", "Available");

        Product updatedProduct = createProduct("101", "Gaming Laptop", "Electronics",
                35000.00, 8, "Seller1", "Available");

        when(productRepository.findById("101")).thenReturn(Mono.just(existingProduct));

        when(productRepository.save(existingProduct))
                .thenReturn(Mono.just(existingProduct));

        Product result = productService.updateProduct("101", updatedProduct).block();

        assertNotNull(result);
        assertEquals("101", result.getId());
        assertEquals("Gaming Laptop", result.getProductName());
        assertEquals(35000.00, result.getPrice());
        assertEquals(8, result.getQuantityAvailable());

        verify(productRepository).findById("101");
        verify(productRepository).save(existingProduct);
    }

    // Test deleting a product
    @Test
    void testDeleteProduct() {

        when(productRepository.deleteById("101")).thenReturn(Mono.empty());

        productService.deleteProduct("101").block();

        verify(productRepository).deleteById("101");
    }

    // Test searching products by name
    @Test
    void testSearchProductsByName() {

        Product product1 = createProduct("101", "Laptop", "Electronics",
                25000.00, 5, "Seller1", "Available");

        Product product2 = createProduct("102", "Phone", "Electronics",
                15000.00, 10, "Seller2", "Available");

        Product product3 = createProduct("103", "Keyboard", "Accessories",
                1500.00, 20, "Seller1", "Available");

        when(productRepository.findAll()).thenReturn(
                Flux.just(product1, product2, product3));

        List<Product> result = productService
                .searchProductsByName("laptop")
                .collectList()
                .block();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Laptop", result.get(0).getProductName());

        verify(productRepository).findAll();
    }

    // Test searching products by category
    @Test
    void testSearchProductsByCategory() {

        Product product1 = createProduct("101", "Laptop", "Electronics",
                25000.00, 5, "Seller1", "Available");

        Product product2 = createProduct("102", "Phone", "Electronics",
                15000.00, 10, "Seller2", "Available");

        Product product3 = createProduct("103", "Keyboard", "Accessories",
                1500.00, 20, "Seller1", "Available");

        when(productRepository.findAll()).thenReturn(
                Flux.just(product1, product2, product3));

        List<Product> result = productService
                .searchProductsByCategory("Electronics")
                .collectList()
                .block();

        assertNotNull(result);
        assertEquals(2, result.size());

        verify(productRepository).findAll();
    }

    // Helper method for creating sample products
    private Product createProduct(String id, String productName,
            String category, double price, Integer quantityAvailable,
            String sellerId, String status) {

        Product product = new Product();

        product.setId(id);
        product.setProductName(productName);
        product.setDescription("Sample product description");
        product.setCategory(category);
        product.setPrice(price);
        product.setQuantityAvailable(quantityAvailable);
        product.setSellerId(sellerId);
        product.setStatus(status);

        return product;
    }
}
