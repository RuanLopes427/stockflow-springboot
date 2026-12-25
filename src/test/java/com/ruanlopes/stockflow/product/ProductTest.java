package com.ruanlopes.stockflow.product;

import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @Test
    public void shouldStartWithZeroStockAndCost_whenCreated() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                10,
                new Category("Electronics"));

        assertEquals(0, product.getCurrentStock());
        assertEquals(BigDecimal.ZERO, product.getAverageCost());
    }

    @Test
    public void shouldBeActive_whenCreated() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                10,
                new Category("Electronics"));

        assertTrue(product.isActive());
    }

    @Test
    public void shouldBecomeInactive_whenStockIsZero() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                10,
                new Category("Electronics"));

        product.deactivate();

        assertFalse(product.isActive());
    }


    @Test
    public void shouldNotDeactivate_whenProductHasStock() {

        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                10,
                new Category("Electronics"));
        ReflectionTestUtils.setField(product, "currentStock", 5);

        BusinessRuleException e = assertThrows(BusinessRuleException.class, product::deactivate);
        assertEquals(ErrorCode.PRODUCT_HAS_STOCK, e.getCode());
        assertTrue(product.isActive());
    }

    @Test
    public void shouldBecomeActivate_whenReactivated() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                1,
                new Category("Electronics"));

        product.deactivate();
        product.activate();


        assertTrue(product.isActive());
    }

    @Test
    public void shouldBeLowStock_whenStockIsBelowMinimum() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));

        assertTrue(product.isLowStock());

    }

    @Test
    public void shouldBeLowStock_whenStockEqualsMinimum() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));

        ReflectionTestUtils.setField(product, "currentStock", 5);
        assertTrue(product.isLowStock());
    }

    @Test
    public void shouldNotBeLowStock_whenStockIsAboveMinimum() {

        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));

        ReflectionTestUtils.setField(product, "currentStock", 6);
        assertFalse(product.isLowStock());
    }

    @Test
    public void shouldNotBeLowStock_whenProductIsInactive() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));

        product.deactivate();
        assertFalse(product.isLowStock());

    }

    @Test
    public void shouldIncreaseStockAndSetAverageCost_whenFirstEntry() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));


        product.increaseStock(10, BigDecimal.valueOf(5.000));

        assertEquals(10, product.getCurrentStock());
        assertEquals(0, BigDecimal.valueOf(5.000).compareTo(product.getAverageCost()));

    }

    @Test
    public void shouldNotIncreaseStock_whenProductIsInactive() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));

        product.deactivate();

        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> product.increaseStock(1, BigDecimal.valueOf(200.000)));
        assertEquals(ErrorCode.PRODUCT_INACTIVE, e.getCode());
    }

    @Test
    public void shouldNotIncreaseStock_whenQuantityIsZeroOrNegative() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));


        BusinessRuleException e =  assertThrows(BusinessRuleException.class, () -> product.increaseStock(0, BigDecimal.valueOf(200.000)));
        assertEquals(ErrorCode.INVALID_QUANTITY, e.getCode());

        BusinessRuleException e1 =  assertThrows(BusinessRuleException.class, () -> product.increaseStock(-1, BigDecimal.valueOf(200.000)));
        assertEquals(ErrorCode.INVALID_QUANTITY, e1.getCode());
    }

    @Test
    public void shouldRecalculateAverageCost_whenProductAlreadyHasStock() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));

        product.increaseStock(10, BigDecimal.valueOf(999.00));
        assertEquals(10, product.getCurrentStock());

        assertEquals(0, BigDecimal.valueOf(999.00).compareTo(product.getAverageCost()));

        product.increaseStock(3, BigDecimal.valueOf(900.00));
        assertEquals(13, product.getCurrentStock());

        assertEquals(0, BigDecimal.valueOf(976.1538).compareTo(product.getAverageCost()));
    }

    @Test
    public void shouldRoundAverageCost(){

        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));

        product.increaseStock(7, BigDecimal.valueOf(5.00));
        product.increaseStock(1, BigDecimal.valueOf(5.01));

        assertEquals(0, BigDecimal.valueOf(5.0012).compareTo(product.getAverageCost()));

    }

    @Test
    public void shouldDecreaseStock() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));

        product.increaseStock(10, BigDecimal.valueOf(200.0000));

        product.decreaseStock(2);

        assertEquals(8, product.getCurrentStock());
        assertEquals(0, BigDecimal.valueOf(200.0000).compareTo(product.getAverageCost()));
    }

    @Test
    public void shouldNotDecreaseStock_whenQuantityIsZeroOrNegative() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));

        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> product.decreaseStock(0));
        assertEquals(ErrorCode.INVALID_QUANTITY, e.getCode());

        BusinessRuleException e1 = assertThrows(BusinessRuleException.class, () -> product.decreaseStock(-1));
        assertEquals(ErrorCode.INVALID_QUANTITY, e1.getCode());
    }

    @Test
    public void shouldNotDecreaseStock_whenQuantityIsGreaterThanStock() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));

        product.increaseStock(20, BigDecimal.valueOf(100.00));

        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> product.decreaseStock(21));
        assertEquals(ErrorCode.INSUFFICIENT_STOCK, e.getCode());

        assertEquals(20, product.getCurrentStock());
    }

    @Test
    public void shouldNotDecreaseStock_whenProductIsInactive(){
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));

        product.deactivate();

        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> product.decreaseStock(2));
        assertEquals(ErrorCode.PRODUCT_INACTIVE, e.getCode());
    }

    @Test
    public void shouldDecreaseStockToZero_whenQuantityEqualsStock(){
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));

        product.increaseStock(15, BigDecimal.valueOf(100.0000));
        product.decreaseStock(15);

        assertEquals(0, product.getCurrentStock());

    }

    @Test
    public void shouldRestoreBalanceAndAverageCost_whenRevertTo(){
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));

        product.increaseStock(15, BigDecimal.valueOf(100.0000));

        assertEquals(0, BigDecimal.valueOf(100.0000).compareTo(product.getAverageCost()));
        assertEquals(15, product.getCurrentStock());

        product.revertTo(10, BigDecimal.valueOf(90.00));

        assertEquals(0, BigDecimal.valueOf(90.00).compareTo(product.getAverageCost()));
        assertEquals(10, product.getCurrentStock());

    }

    @Test
    public void shouldReturnError_whenProductIsInactiveToRevert(){
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));
        product.deactivate();

        BusinessRuleException e =  assertThrows(BusinessRuleException.class, () -> product.revertTo(6, BigDecimal.valueOf(202.00)));
        assertEquals(ErrorCode.PRODUCT_INACTIVE, e.getCode());
        assertEquals(0, product.getCurrentStock());
        assertEquals(0, BigDecimal.ZERO.compareTo(product.getAverageCost()));
    }
}