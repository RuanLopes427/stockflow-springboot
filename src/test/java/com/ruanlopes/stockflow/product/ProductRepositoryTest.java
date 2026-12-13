package com.ruanlopes.stockflow.product;

import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.category.CategoryRepository;
import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;


@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProductRepositoryTest {


    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    public void shouldFindSku_whenProductHasIt(){
        Category category = new Category("Electronics");
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                category);

        categoryRepository.save(category);
        product = productRepository.save(product);


        boolean result = productRepository.existsBySku(product.getSku());

        assertTrue(result);
    }

    @Test
    public void shouldNotFindSku_whenProductNotHasIt(){

        Category category = new Category("Electronics");
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                category);

        boolean result = productRepository.existsBySku(product.getSku());
        assertFalse(result);
    }

    @Test
    public void shouldRejectProduct_whenSkuIsDuplicate(){

        Category category = new Category("Electronics");
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                category);

        categoryRepository.saveAndFlush(category);
        productRepository.saveAndFlush(product);

        Product product1 = new Product(
                "ABC123",
                "TV",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(1199.99),
                5,
                category);

        assertThrows(DataIntegrityViolationException.class, () -> productRepository.saveAndFlush(product1));
    }

    @Test
    public void shouldCheckCreatedAtAndUpdateAtAreNull_whenInstancesAndNotNullInDatabase(){

        Category category = new Category("Electronics");
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                category);

        assertNull(product.getCreatedAt());
        assertNull(product.getUpdatedAt());

        categoryRepository.save(category);
        productRepository.save(product);

        assertNotNull(product.getUpdatedAt());
        assertNotNull(product.getCreatedAt());
    }

    @Test
    public void shouldCheckCategoryIdExists(){
        Category category = new Category("Electronics");
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                category);

        category = categoryRepository.save(category);
        productRepository.save(product);

        assertTrue(productRepository.existsByCategoryId(category.getId()));
    }

    @Test
    public void shouldReturnFalse_whenCategoryHasNoProducts() {

        Category category = categoryRepository.save(
                new Category("Electronics")
        );

        assertFalse(productRepository.existsByCategoryId(category.getId()));
    }


}