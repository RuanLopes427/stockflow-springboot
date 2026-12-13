package com.ruanlopes.stockflow.category;

import com.ruanlopes.stockflow.category.dto.CategoryRequest;
import com.ruanlopes.stockflow.category.dto.CategoryResponse;
import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.DuplicateResourceException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.product.ProductRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @InjectMocks
    private CategoryService categoryService;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @Test
    public void shouldCreateCategory_whenNameIsAvailable() {

        //Arrange: preparement
        CategoryRequest categoryRequest = new CategoryRequest("Electronics");
        Mockito.when(categoryRepository.existsByNameIgnoreCase("Electronics")).thenReturn(false);

        //Act: execution
        CategoryResponse categoryResponse = categoryService.create(categoryRequest);

        //Assert: verification
        assertNotNull(categoryResponse);
        Assertions.assertEquals("Electronics", categoryResponse.name());

        Mockito.verify(categoryRepository).save(Mockito.any(Category.class));

    }

    @Test
    public void shouldNotCreateCategory_whenNameAlreadyExists() {

        CategoryRequest categoryRequest = new CategoryRequest("Electronics");

        Mockito.when(categoryRepository.existsByNameIgnoreCase("Electronics")).thenReturn(true);
        Assertions.assertThrows(DuplicateResourceException.class, () -> categoryService.create(categoryRequest));

        Mockito.verify(categoryRepository, Mockito.never()).save(Mockito.any(Category.class));
    }

    @Test
    public void shouldReturnCategory_whenIdExists() {

        Category category = new Category("Electronics");
        ReflectionTestUtils.setField(category, "id", 1L);
        Mockito.when(categoryRepository.findById(category.getId())).thenReturn(Optional.of(category));

        CategoryResponse categoryResponse = categoryService.findById(1L);

        Assertions.assertEquals(category.getId(), categoryResponse.id());
    }

    @Test
    public void shouldThrowNotFound_whenIdDoesNotExist() {

        Mockito.when(categoryRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> categoryService.findById(1L));
    }


    @Test
    public void shouldRenameCategory_whenOnlyLetterCaseChanges() {
        Category category = new Category("DRINK");
        ReflectionTestUtils.setField(category, "id", 1L);

        CategoryRequest categoryRequest = new CategoryRequest("drink");

        Mockito.when(categoryRepository.findById(category.getId())).thenReturn(Optional.of(category));
        Mockito.when(categoryRepository.existsByNameIgnoreCaseAndIdNot(categoryRequest.name(), 1L)).thenReturn(false);
        Mockito.when(categoryRepository.save(Mockito.any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse categoryResponse = categoryService.update(1L, categoryRequest);

        assertEquals("drink", categoryResponse.name());

    }

    @Test
    public void shouldNotRenameCategory_whenNameBelongsToAnotherCategory() {

        CategoryRequest categoryRequest = new CategoryRequest("Electronics");
        Category category = new Category("Electronics");
        Mockito.when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        Mockito.when(categoryRepository.existsByNameIgnoreCaseAndIdNot(categoryRequest.name(), 1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> categoryService.update(1L, categoryRequest));

        Mockito.verify(categoryRepository, Mockito.never()).save(Mockito.any(Category.class));
    }


    @Test
    public void shouldNotDeleteCategory_whenIdDoesNotExist() {

        Mockito.when(categoryRepository.existsById(1L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> categoryService.delete(1L));

        Mockito.verify(categoryRepository, Mockito.never()).deleteById(1L);
    }

    @Test
    public void shouldNotDeleteCategory_whenHasProduct(){

        Mockito.when(categoryRepository.existsById(1L)).thenReturn(true);
        Mockito.when(productRepository.existsByCategoryId(1L)).thenReturn(true);

        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> categoryService.delete(1L));
        assertEquals(ErrorCode.CATEGORY_HAS_PRODUCTS, e.getCode());

        Mockito.verify(categoryRepository, Mockito.never()).deleteById(1L);
    }

    @Test
    public void shouldDeleteCategory_whenHasNoProducts(){

        Mockito.when(categoryRepository.existsById(1L)).thenReturn(true);
        Mockito.when(productRepository.existsByCategoryId(1L)).thenReturn(false);

        categoryService.delete(1L);

        Mockito.verify(categoryRepository).deleteById(1L);

    }
}