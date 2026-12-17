package com.ruanlopes.stockflow.stock;

import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.product.Product;
import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import com.ruanlopes.stockflow.stock.enums.MovementReason;
import com.ruanlopes.stockflow.stock.enums.MovementType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class StockMovementTest {

    @Test
    public void shouldReturnNewStockMovementCorrect(){

        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));

        product.increaseStock(10, BigDecimal.valueOf(5.00));

        StockMovement stockMovement = new StockMovement(
                MovementType.IN,
                MovementReason.CUSTOMER_RETURN,
                2,
                BigDecimal.valueOf(200.00),
                null,
                product
        );

        assertInstanceOf(StockMovement.class, stockMovement);
        assertEquals(10, stockMovement.getBalanceAfter());
        assertEquals(0, BigDecimal.valueOf(5.00).compareTo(stockMovement.getAverageCostAfter()));
    }

    @Test
    public void shouldNotChange_whenProductAlter() {
        Product product = new Product(
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                5,
                new Category("Electronics"));

        product.increaseStock(10, BigDecimal.valueOf(5.00));

        StockMovement stockMovement = new StockMovement(
                MovementType.OUT,
                MovementReason.SALE,
                2,
                BigDecimal.valueOf(200.00),
                null,
                product
        );

        product.increaseStock(30, BigDecimal.valueOf(6.00));

    assertEquals(10, stockMovement.getBalanceAfter());
    assertEquals(0, BigDecimal.valueOf(5.00).compareTo(stockMovement.getAverageCostAfter()));
    }

}