package com.pluralsight.northwind_traders_springboot.services;

import com.pluralsight.northwind_traders_springboot.models.Product;
import com.pluralsight.northwind_traders_springboot.repositories.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void getAllProducts_returnsAllProductsFromRepository() {
        Product p1 = product(1L, "Chai", "Beverages", "18.00");
        Product p2 = product(2L, "Chang", "Beverages", "19.00");
        when(productRepository.findAll()).thenReturn(List.of(p1, p2));

        List<Product> result = productService.getAllProducts();

        assertEquals(List.of(p1, p2), result);
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void getAllProducts_returnsEmptyList_whenRepositoryHasNoProducts() {
        when(productRepository.findAll()).thenReturn(List.of());

        List<Product> result = productService.getAllProducts();

        assertTrue(result.isEmpty());
        verify(productRepository).findAll();
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void getProductById_returnsEmptyOptional_whenIdDoesNotExist() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Product> result = productService.getProductById(999L);

        assertTrue(result.isEmpty());
        verify(productRepository).findById(999L);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void getProductById_returnsPopulatedOptional_whenIdExists() {
        Product product = product(14L, "Smoked Tofu", "Produce", "23.25");
        when(productRepository.findById(14L)).thenReturn(Optional.of(product));

        Optional<Product> result = productService.getProductById(14L);

        assertTrue(result.isPresent());
        assertSame(product, result.get());
        verify(productRepository).findById(14L);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void addNewProduct_savesAndReturnsValidProduct_includingZeroPriceBoundary() {
        Product input = product(null, "Sample Tea", "Beverages", "0.00");
        Product saved = product(50L, "Sample Tea", "Beverages", "0.00");
        when(productRepository.save(input)).thenReturn(saved);

        Product result = productService.addNewProduct(input);

        assertSame(saved, result);
        verify(productRepository).save(input);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void addNewProduct_rejectsBlankNameWithIllegalArgumentException_withoutCallingSave() {
        Product input = product(null, "   ", "Beverages", "18.00");

        assertThrows(IllegalArgumentException.class, () -> productService.addNewProduct(input));
        verify(productRepository, never()).save(any());
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void addNewProduct_rejectsNegativePriceWithIllegalArgumentException_withoutCallingSave() {
        Product input = product(null, "Chai", "Beverages", "-1.00");

        assertThrows(IllegalArgumentException.class, () -> productService.addNewProduct(input));
        verify(productRepository, never()).save(any());
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void addNewProduct_rejectsBlankCategoryWithIllegalArgumentException_withoutCallingSave() {
        Product input = product(null, "Chai", "   ", "18.00");

        assertThrows(IllegalArgumentException.class, () -> productService.addNewProduct(input));
        verify(productRepository, never()).save(any());
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void addNewProduct_throwsNullPointerException_whenNameIsNullDueToCurrentCheckOrder() {
        Product input = product(null, null, "Beverages", "18.00");

        assertThrows(NullPointerException.class, () -> productService.addNewProduct(input));
        verifyNoInteractions(productRepository);
    }

    @Test
    void addNewProduct_throwsNullPointerException_whenCategoryIsNullDueToCurrentCheckOrder() {
        Product input = product(null, "Chai", null, "18.00");

        assertThrows(NullPointerException.class, () -> productService.addNewProduct(input));
        verifyNoInteractions(productRepository);
    }

    @Test
    void addNewProduct_throwsNullPointerException_whenPriceIsNullDueToCurrentCheckOrder() {
        Product input = product(null, "Chai", "Beverages", null);

        assertThrows(NullPointerException.class, () -> productService.addNewProduct(input));
        verifyNoInteractions(productRepository);
    }

    @Test
    void deleteProduct_callsDeleteByIdAndReturnsNothing() {
        productService.deleteProduct(14L);

        verify(productRepository).deleteById(14L);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void deleteProduct_doesNotCallFindAllOrSave() {
        productService.deleteProduct(14L);

        verify(productRepository).deleteById(14L);
        verify(productRepository, never()).findAll();
        verify(productRepository, never()).save(any());
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void getProductsByName_delegatesAndReturnsMatchingProducts() {
        Product tofu = product(14L, "Smoked Tofu", "Produce", "23.25");
        when(productRepository.findByNameContainingIgnoreCase("tofu")).thenReturn(List.of(tofu));

        List<Product> result = productService.getProductsByName("tofu");

        assertEquals(List.of(tofu), result);
        verify(productRepository).findByNameContainingIgnoreCase("tofu");
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void getProductsByName_returnsEmptyList_whenNoProductsMatch() {
        when(productRepository.findByNameContainingIgnoreCase("missing")).thenReturn(List.of());

        List<Product> result = productService.getProductsByName("missing");

        assertTrue(result.isEmpty());
        verify(productRepository).findByNameContainingIgnoreCase("missing");
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void getProductsByCategory_delegatesAndReturnsMatchingProducts() {
        Product tea = product(1L, "Chai", "Beverages", "18.00");
        when(productRepository.findByCategoryIgnoreCase("beverages")).thenReturn(List.of(tea));

        List<Product> result = productService.getProductsByCategory("beverages");

        assertEquals(List.of(tea), result);
        verify(productRepository).findByCategoryIgnoreCase("beverages");
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void getProductsByCategory_returnsEmptyList_whenNoProductsMatch() {
        when(productRepository.findByCategoryIgnoreCase("unknown")).thenReturn(List.of());

        List<Product> result = productService.getProductsByCategory("unknown");

        assertTrue(result.isEmpty());
        verify(productRepository).findByCategoryIgnoreCase("unknown");
        verifyNoMoreInteractions(productRepository);
    }

    private Product product(Long id, String name, String category, String price) {
        Product p = new Product();
        p.setProductId(id);
        p.setName(name);
        p.setCategory(category);
        if (price != null) {
            p.setPrice(new BigDecimal(price));
        }
        return p;
    }
}