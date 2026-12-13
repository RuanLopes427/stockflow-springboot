package com.ruanlopes.stockflow.product;

import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.category.CategoryRepository;
import com.ruanlopes.stockflow.common.exception.DuplicateResourceException;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.product.dto.ProductCreateRequest;
import com.ruanlopes.stockflow.product.dto.ProductResponse;
import com.ruanlopes.stockflow.product.dto.ProductUpdateRequest;
import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;


    @Test
    public void shouldCreate_whenProductIsAvailable(){
        ProductCreateRequest productCreateRequest = new ProductCreateRequest(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                1L);

        Mockito.when(productRepository.existsBySku("ABC123")).thenReturn(false);
        Mockito.when(categoryRepository.findById(1L)).thenReturn(Optional.of(new Category("Electronics")));
        Mockito.when(productRepository.save(Mockito.any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse productResponse = productService.create(productCreateRequest);

        assertEquals("ABC123", productResponse.sku());
        assertEquals("Smartphone", productResponse.name());

        Mockito.verify(productRepository).save(Mockito.any(Product.class));
    }

    @Test
    public void shouldReturnDuplicateException_whenSkuAlreadyExists(){
        ProductCreateRequest productCreateRequest = new ProductCreateRequest(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                1L);

        Mockito.when(productRepository.existsBySku("ABC123")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> productService.create(productCreateRequest));

        Mockito.verify(productRepository, Mockito.never()).save(Mockito.any(Product.class));
    }

    @Test
    public void shouldReturnResourceNotFound_whenCategoryNotExists(){
        ProductCreateRequest productCreateRequest = new ProductCreateRequest(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                1L);

        Mockito.when(productRepository.existsBySku("ABC123")).thenReturn(false);
        Mockito.when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.create(productCreateRequest));

        Mockito.verify(productRepository, Mockito.never()).save(Mockito.any(Product.class));
    }

    @Test
    public void shouldReturnProduct_whenIdIsAvailable(){
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                new Category("Electronics"));

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductResponse productResponse = productService.findById(1L);

        assertEquals("ABC123", productResponse.sku());
        assertEquals("Smartphone", productResponse.name());
    }

    @Test
    public void shouldReturnResourceNotFound_whenProductNotExits(){

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.findById(1L));
    }

    @Test
    public void shouldReturnSuccessUpdate_whenAllRight(){

        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                new Category("Televisions"));

        ProductUpdateRequest productUpdateRequest = new ProductUpdateRequest(
                "TV",
                "4K",
                UnitOfMeasure.CX,
                BigDecimal.valueOf(3999.99),
                10,
                1L);

        Category categoryUpdate = new Category("Electronics");

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        Mockito.when(categoryRepository.findById(1L)).thenReturn(Optional.of(categoryUpdate));

        ProductResponse productResponse = productService.update(1L, productUpdateRequest);

        assertEquals("TV", productResponse.name());
        assertEquals("ABC123", productResponse.sku());
        assertEquals(UnitOfMeasure.CX, productResponse.unit());
        assertEquals("TV", product.getName());
        assertEquals(categoryUpdate.getName(), productResponse.category().name());
        assertEquals(categoryUpdate, product.getCategory());

        Mockito.verify(productRepository).flush();
    }

    @Test
    public void shouldThrowResourceNotFound_whenProductNotExists(){

        ProductUpdateRequest productUpdateRequest = new ProductUpdateRequest(
                "TV",
                "4K",
                UnitOfMeasure.CX,
                BigDecimal.valueOf(3999.99),
                10,
                1L);

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.update(1L, productUpdateRequest));
    }

    @Test
    public void shouldThrowResourceNotFound_whenCategoryNotExists(){

        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                new Category("Electronics"));

        ProductUpdateRequest productUpdateRequest = new ProductUpdateRequest(
                "TV",
                "4K",
                UnitOfMeasure.CX,
                BigDecimal.valueOf(3999.99),
                10,
                1L);

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        Mockito.when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.update(1L, productUpdateRequest));
        assertEquals("Smartphone", product.getName());
    }


    @Test
    public void shouldReturnSuccessActivate_whenIdIsAvailable(){
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                new Category("Electronics"));

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        product.deactivate();
        productService.activate(1L);

        assertTrue(product.isActive());
    }

    @Test
    public void shouldThrowResourceNotFound_whenProductNotExistsToActivate(){

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.activate(1L));
    }

    @Test
    public void shouldReturnSuccessDeactivate_whenIdIsAvailable(){
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                new Category("Electronics"));

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        productService.deactivate(1L);

        assertFalse(product.isActive());
    }

    @Test
    public void shouldThrowResourceNotFound_whenProductNotExistsToDeactivate(){

        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.deactivate(1L));
    }

    @Test
    public void shouldReturnPageOfResponses_whenListing(){

        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                new Category("Electronics"));

        Mockito.when(productRepository
                        .findAll(Mockito.any(Specification.class), Mockito.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(product)));


        Page<ProductResponse> productResponsePage =
                productService.findAll(PageRequest.of(0,20),
                        null, null, null, null);

        assertEquals(1, productResponsePage.getTotalElements());
        assertEquals("ABC123", productResponsePage.getContent().get(0).sku());
    }



}