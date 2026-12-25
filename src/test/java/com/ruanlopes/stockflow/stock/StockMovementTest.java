package com.ruanlopes.stockflow.stock;

import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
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

    @Test
    public void shouldRestoreProductAndCreateReversal(){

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

        StockMovement newStockMovement = stockMovement.reverse(6, BigDecimal.valueOf(260.90));

        assertEquals(6, product.getCurrentStock());
        assertEquals(0, BigDecimal.valueOf(260.90).compareTo(product.getAverageCost()));
        assertEquals(MovementType.IN, newStockMovement.getType());
        assertEquals(MovementReason.REVERSAL, newStockMovement.getReason());
        assertEquals(stockMovement.getQuantity(), newStockMovement.getQuantity());
        assertEquals(stockMovement.getUnitCost(), newStockMovement.getUnitCost());
        assertEquals(product, newStockMovement.getProduct());
        assertEquals(stockMovement, newStockMovement.getReversedMovement());
        assertEquals(6, newStockMovement.getBalanceAfter());
        assertEquals(0, BigDecimal.valueOf(260.90).compareTo(newStockMovement.getAverageCostAfter()));
    }

    @Test
    public void shouldNotReverse_whenReasonIsReversalOrPurchaseReceipt(){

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
                MovementReason.REVERSAL,
                2,
                BigDecimal.valueOf(200.00),
                null,
                product
        );

        StockMovement stockMovement1 = new StockMovement(
                MovementType.OUT,
                MovementReason.PURCHASE_RECEIPT,
                2,
                BigDecimal.valueOf(200.00),
                null,
                product);

    BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> stockMovement.reverse(5, BigDecimal.valueOf(2020.00)));
    BusinessRuleException e1 = assertThrows(BusinessRuleException.class, () -> stockMovement1.reverse(5, BigDecimal.valueOf(2020.00)));
    assertEquals(ErrorCode.MOVEMENT_NOT_REVERSIBLE, e.getCode());
    assertEquals(ErrorCode.MOVEMENT_NOT_REVERSIBLE, e1.getCode());

    }

    @Test
    public void shouldNotReverse_whenPreviousSnapshotIsNegative(){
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

        BusinessRuleException e = assertThrows(BusinessRuleException.class, () -> stockMovement.reverse(-1, BigDecimal.valueOf(2020.00)));
        BusinessRuleException e1 = assertThrows(BusinessRuleException.class, () -> stockMovement.reverse(5, BigDecimal.valueOf(-1.000)));
        assertEquals(ErrorCode.INVALID_QUANTITY, e.getCode());
        assertEquals(ErrorCode.INVALID_QUANTITY, e1.getCode());
    }

}