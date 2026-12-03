package com.ruanlopes.stockflow.category;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CategoryRepositoryTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    public void shouldFindName_whenOnlyLetterCaseDiffers(){

        Category category = new Category("Drink");

        categoryRepository.save(category);

        boolean result = categoryRepository.existsByNameIgnoreCase("DRINK");

        assertTrue(result);
    }

    @Test
    public void shouldNotFindName_whenNoCategoryHasIt(){

        boolean result = categoryRepository.existsByNameIgnoreCase("Drink");

        assertFalse(result);
    }

    @Test
    public void shouldIgnoreItself_whenCheckingDuplicateWithOwnId(){

        Category category = new Category("Drink");

        category = categoryRepository.save(category);

        boolean result = categoryRepository.existsByNameIgnoreCaseAndIdNot("DRINK", category.getId());

        assertFalse(result);
    }

    @Test
    public void shouldFindDuplicate_whenAnotherCategoryHasName(){
        Category categoryDrink = new Category("Drink");
        Category categoryCleaning = new Category("Cleaning");

        categoryRepository.save(categoryDrink);
        categoryCleaning = categoryRepository.save(categoryCleaning);

        boolean result = categoryRepository.existsByNameIgnoreCaseAndIdNot("drink", categoryCleaning.getId());

        assertTrue(result);
    }

    @Test
    public void shouldRejectDuplicateName_atDatabaseLevel(){
        Category category = new Category("Drink");
        categoryRepository.saveAndFlush(category);

        Category category1 = new Category("Drink");

        assertThrows(DataIntegrityViolationException.class, () -> categoryRepository.saveAndFlush(category1));

    }

}