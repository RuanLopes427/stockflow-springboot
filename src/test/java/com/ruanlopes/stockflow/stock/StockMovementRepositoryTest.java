package com.ruanlopes.stockflow.stock;

import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.category.CategoryRepository;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.product.Product;
import com.ruanlopes.stockflow.product.ProductRepository;
import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import com.ruanlopes.stockflow.stock.enums.MovementReason;
import com.ruanlopes.stockflow.stock.enums.MovementType;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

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

    @Test
    public void shouldFindLastAndPreviousMovementOfEachProduct(){
        Category cat = new Category("Electronics");

        testEntityManager.persist(cat);

        Product product = new Product("ABC123", "Smartphone", null, UnitOfMeasure.UN, BigDecimal.valueOf(299.99), 5, cat);
        product.increaseStock(100, BigDecimal.valueOf(150.00));
        testEntityManager.persist(product);

        Product product1 = new Product("ANDD100220", "Headset", "Product test", UnitOfMeasure.CX, BigDecimal.valueOf(12.500), 20, cat);
        product1.increaseStock(250, BigDecimal.valueOf(5.000));
        testEntityManager.persist(product1);

        StockMovement stockMovement1 = new StockMovement(
                MovementType.IN,
                MovementReason.CUSTOMER_RETURN,
                10,
                BigDecimal.valueOf(100.29),
                "Purchase movement",
                product
        );
        testEntityManager.persist(stockMovement1);

        StockMovement stockMovement2 = new StockMovement(
                MovementType.OUT,
                MovementReason.SALE,
                3,
                BigDecimal.valueOf(100.29),
                "Sale movement",
                product
        );
        testEntityManager.persist(stockMovement2);

        StockMovement stockMovement3 = new StockMovement(
                MovementType.IN,
                MovementReason.PURCHASE_RECEIPT,
                5,
                BigDecimal.valueOf(100.29),
                "Return movement",
                product1
        );
        testEntityManager.persist(stockMovement3);

        StockMovement stockMovement4 = new StockMovement(
                MovementType.OUT,
                MovementReason.LOSS,
                2,
                BigDecimal.valueOf(100.29),
                "Loss movement",
                product1
        );
        testEntityManager.persist(stockMovement4);

        StockMovement stockMovement5 = new StockMovement(
                MovementType.IN,
                MovementReason.INVENTORY_ADJUSTMENT,
                8,
                BigDecimal.valueOf(100.29),
                "Stock adjustment",
                product
        );
        testEntityManager.persist(stockMovement5);

        Optional<StockMovement> optionalStockMovement = stockMovementRepository.findFirstByProductIdOrderByIdDesc(product.getId());
        Optional<StockMovement> optionalStockMovement1 = stockMovementRepository.findFirstByProductIdOrderByIdDesc(product1.getId());

        Optional<StockMovement> lessThan = stockMovementRepository.findFirstByProductIdAndIdLessThanOrderByIdDesc(product.getId(), stockMovement5.getId());
        Optional<StockMovement> lessThan1 = stockMovementRepository.findFirstByProductIdAndIdLessThanOrderByIdDesc(product1.getId(), stockMovement4.getId());
        Optional<StockMovement> lessThan2 = stockMovementRepository.findFirstByProductIdAndIdLessThanOrderByIdDesc(product.getId(), stockMovement1.getId());
        Optional<StockMovement> lessThan3 = stockMovementRepository.findFirstByProductIdAndIdLessThanOrderByIdDesc(product1.getId(), stockMovement3.getId());

        assertTrue(optionalStockMovement.isPresent());
        assertTrue(optionalStockMovement1.isPresent());
        assertTrue(lessThan.isPresent());
        assertTrue(lessThan1.isPresent());
        assertTrue(lessThan2.isEmpty());
        assertTrue(lessThan3.isEmpty());

        assertEquals(stockMovement5.getId(), optionalStockMovement.get().getId());
        assertEquals(stockMovement4.getId(), optionalStockMovement1.get().getId());
        assertEquals(stockMovement2.getId(), lessThan.get().getId());
        assertEquals(stockMovement3.getId(), lessThan1.get().getId());
    }

    @Test
    public void shouldRejectSecondReversalOfSameMovement_atDatabaseLevel(){

            Category cat = new Category("Electronics");
            testEntityManager.persist(cat);

            Product product = new Product(
                    "ABC123",
                    "Smartphone",
                    null,
                    UnitOfMeasure.UN,
                    BigDecimal.valueOf(299.99),
                    5,
                    cat
            );
            testEntityManager.persist(product);

            StockMovement original = new StockMovement(
                    MovementType.IN,
                    MovementReason.CUSTOMER_RETURN,
                    10,
                    BigDecimal.valueOf(100.29),
                    "Purchase movement",
                    product
            );

            testEntityManager.persist(original);

            StockMovement reversal1 =
                    original.reverse(10, BigDecimal.valueOf(89.99));

            testEntityManager.persist(reversal1);
            testEntityManager.flush();

            StockMovement reversal2 =
                    original.reverse(10, BigDecimal.valueOf(89.99));

            assertThrows(ConstraintViolationException.class, () -> {
                testEntityManager.persist(reversal2);
                testEntityManager.flush();
            });
        }



}