package com.ruanlopes.stockflow.stock;

import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.category.CategoryRepository;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.product.Product;
import com.ruanlopes.stockflow.product.ProductRepository;
import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import com.ruanlopes.stockflow.stock.enums.MovementReason;
import com.ruanlopes.stockflow.stock.enums.MovementType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class StockMovementRepositoryTest {

    @Autowired
    private StockMovementRepository stockMovementRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private TestEntityManager testEntityManager;


    @Test
    public void shouldCheckCost_whenSaveNewStockMovement(){

        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));

        StockMovement stockMovement = new StockMovement(
                MovementType.IN,
                MovementReason.PURCHASE_RECEIPT,
                2,
                BigDecimal.valueOf(5.0012),
                null,
                product
        );

        categoryRepository.save(product.getCategory());
        productRepository.save(product);
        stockMovement = stockMovementRepository.save(stockMovement);
        testEntityManager.clear();
        StockMovement saved = stockMovementRepository.findById(stockMovement.getId()).orElseThrow(() -> new ResourceNotFoundException(1L));

        assertEquals(0, BigDecimal.valueOf(5.0012).compareTo(saved.getUnitCost()));
    }

    @Test
    public void shouldReturnOnlyMovementsOfGivenProduct(){

        Category cat = new Category("Electronics");
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                cat);
        testEntityManager.persist(cat);
        testEntityManager.persist(product);

        Product product1 = new Product(
                "SKU0001",
                "Television",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(1229.99),
                2,
                cat);

        testEntityManager.persist(product1);

            for(int i = 1; i <= 5; i++){
                StockMovement stockMovement = new StockMovement(
                        MovementType.IN,
                        MovementReason.PURCHASE_RECEIPT,
                        i,
                        BigDecimal.valueOf(5.0012),
                        "Test movement",
                        product
                );
                testEntityManager.persist(stockMovement);

                StockMovement stockMovement1 = new StockMovement(
                        MovementType.OUT,
                        MovementReason.SALE,
                        i + 2,
                        BigDecimal.valueOf(88.2000),
                        "Test movement",
                        product1
                );
                testEntityManager.persist(stockMovement1);
            }

            testEntityManager.flush();
            testEntityManager.clear();

        Page<StockMovement> page =  stockMovementRepository.findByProductId(product.getId(), PageRequest.of(0, 2));

        assertEquals(5, page.getTotalElements());
        assertEquals(2, page.getNumberOfElements());
    }

    @Test
    public void shouldReturnEmptyPage_whenProductHasNoMovements(){

        Category cat = new Category("Electronics");
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                cat);
        testEntityManager.persist(cat);
        testEntityManager.persist(product);

        Page<StockMovement> page = stockMovementRepository.findByProductId(product.getId(), PageRequest.of(0, 2));

        assertEquals(0, page.getTotalElements());
    }
}