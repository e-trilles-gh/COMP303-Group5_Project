package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.marketplace.microservice1.model.Seller;
import com.marketplace.microservice1.repository.SellerRepository;
import com.marketplace.microservice1.service.SellerService;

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
class SellerServiceTest {

    @Mock
    private SellerRepository sellerRepository;

    @InjectMocks
    private SellerService sellerService;


    // Test 1: Get all sellers
    @Test
    void testGetAllSellers() {

        // Arrange
        Seller seller1 = createSeller(
            "101", "John", "John's Store",
            "john@email.com", "09123456789",
            "Manila", LocalDate.of(2025, 1, 10), "Active"
        );

        Seller seller2 = createSeller(
            "102", "Mary", "Mary's Shop",
            "mary@email.com", "09987654321",
            "Quezon City", LocalDate.of(2025, 2, 15), "Active"
        );

        List<Seller> sellers = Arrays.asList(seller1, seller2);

        when(sellerRepository.findAll())
            .thenReturn(Flux.fromIterable(sellers));

        // Act
        List<Seller> result = sellerService.getAllSellers()
            .collectList()
            .block();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John", result.get(0).getSellerName());
        assertEquals("Mary", result.get(1).getSellerName());

        verify(sellerRepository).findAll();
    }


    // Test 2: Get seller by ID
    @Test
    void testGetSellerById() {

        // Arrange
        Seller seller = createSeller(
            "101", "John", "John's Store",
            "john@email.com", "09123456789",
            "Manila", LocalDate.of(2025, 1, 10), "Active"
        );

        when(sellerRepository.findById("101"))
            .thenReturn(Mono.just(seller));

        // Act
        Seller result = sellerService.getSellerById("101")
            .block();

        // Assert
        assertNotNull(result);
        assertEquals("101", result.getId());
        assertEquals("John", result.getSellerName());
        assertEquals("John's Store", result.getBusinessName());

        verify(sellerRepository).findById("101");
    }


    // Test 3: Add a new seller
    @Test
    void testAddSeller() {

        // Arrange
        Seller seller = createSeller(
            "103", "David", "David's Store",
            "david@email.com", "09111222333",
            "Cebu", LocalDate.of(2025, 3, 20), "Active"
        );

        when(sellerRepository.save(seller))
            .thenReturn(Mono.just(seller));

        // Act
        Seller result = sellerService.addSeller(seller)
            .block();

        // Assert
        assertNotNull(result);
        assertEquals("103", result.getId());
        assertEquals("David", result.getSellerName());
        assertEquals("David's Store", result.getBusinessName());
        assertEquals("david@email.com", result.getEmail());

        verify(sellerRepository).save(seller);
    }


    // Test 4: Update an existing seller
    @Test
    void testUpdateSeller() {

        // Arrange
        Seller existingSeller = createSeller(
            "101", "John", "John's Store",
            "john@email.com", "09123456789",
            "Manila", LocalDate.of(2025, 1, 10), "Active"
        );

        Seller updatedSeller = createSeller(
            "101", "John Updated", "John's New Store",
            "johnupdated@email.com", "09999999999",
            "Quezon City", LocalDate.of(2025, 4, 1), "Inactive"
        );

        when(sellerRepository.findById("101"))
            .thenReturn(Mono.just(existingSeller));

        when(sellerRepository.save(existingSeller))
            .thenReturn(Mono.just(existingSeller));

        // Act
        Seller result = sellerService.updateSeller("101", updatedSeller)
            .block();

        // Assert
        assertNotNull(result);
        assertEquals("101", result.getId());
        assertEquals("John Updated", result.getSellerName());
        assertEquals("John's New Store", result.getBusinessName());
        assertEquals("johnupdated@email.com", result.getEmail());
        assertEquals("09999999999", result.getPhone());
        assertEquals("Quezon City", result.getBusinessAddress());
        assertEquals(LocalDate.of(2025, 4, 1), result.getRegistrationDate());
        assertEquals("Inactive", result.getStatus());

        verify(sellerRepository).findById("101");
        verify(sellerRepository).save(existingSeller);
    }


    // Test 5: Delete a seller
    @Test
    void testDeleteSeller() {

        // Arrange
        when(sellerRepository.deleteById("101"))
            .thenReturn(Mono.empty());

        // Act
        sellerService.deleteSeller("101").block();

        // Assert
        verify(sellerRepository).deleteById("101");
    }


    // Helper method to create a Seller object
    private Seller createSeller(
        String id,
        String sellerName,
        String businessName,
        String email,
        String phone,
        String businessAddress,
        LocalDate registrationDate,
        String status
    ) {

        Seller seller = new Seller();

        seller.setId(id);
        seller.setSellerName(sellerName);
        seller.setBusinessName(businessName);
        seller.setEmail(email);
        seller.setPhone(phone);
        seller.setBusinessAddress(businessAddress);
        seller.setRegistrationDate(registrationDate);
        seller.setStatus(status);

        return seller;
    }

}
