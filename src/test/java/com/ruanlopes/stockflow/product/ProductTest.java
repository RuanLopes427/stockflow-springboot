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

        BusinessRuleException e =  assertThrows(BusinessRuleException.class, product::deactivate);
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
        ReflectionTestUtils.setField(product, "currentStock", 2);
        product.reactivate();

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
}