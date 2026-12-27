package com.ruanlopes.stockflow.purchase;

import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.product.Product;
import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import com.ruanlopes.stockflow.supplier.Supplier;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PurchaseOrderItemTest {

    @Test
    public void shouldNotCreateItem_whenQuantityIsZero() {

        BusinessRuleException e =
                assertThrows(BusinessRuleException.class,
                () ->new PurchaseOrderItem(buildProduct(), 0, BigDecimal.valueOf(100.01), buildPurchaseOrder()));

        assertEquals(ErrorCode.INVALID_QUANTITY, e.getCode());
    }

    @Test
    public void shouldNotCreateItem_whenUnitCostIsZero(){

        BusinessRuleException e =
                assertThrows(BusinessRuleException.class,
                        () ->new PurchaseOrderItem(buildProduct(), 1, BigDecimal.ZERO, buildPurchaseOrder()));

        assertEquals(ErrorCode.INVALID_UNIT_COST, e.getCode());

    }

    @Test
    public void shouldNotCreateItem_whenProductIsInactive(){

        Product product = buildProduct();
        product.deactivate();

        BusinessRuleException e =
                assertThrows(BusinessRuleException.class,
                        () ->new PurchaseOrderItem(product, 1, BigDecimal.valueOf(1.00), buildPurchaseOrder()));

        assertEquals(ErrorCode.PRODUCT_INACTIVE, e.getCode());
    }

    @Test
    public void shouldCreateItem_whenDataIsValid(){

        Product product = buildProduct();
        PurchaseOrder order = buildPurchaseOrder();

        PurchaseOrderItem item = new PurchaseOrderItem(product, 2, BigDecimal.valueOf(100.0), order);

        assertEquals(product, item.getProduct());
        assertEquals(order, item.getPurchaseOrder());
        assertNotNull(item);
        assertEquals(2, item.getQuantity());
        assertEquals(0, BigDecimal.valueOf(100.00).compareTo(item.getUnitCost()));
        assertEquals(0, BigDecimal.valueOf(200.00).compareTo(item.getSubtotal()));
    }

    private Product buildProduct() {
        Category category = new Category("Electronics");
        return new Product(
                "SMART-001",
                "Smartphone Samsung",
                "Smartphone Samsung Galaxy 256GB",
                UnitOfMeasure.UN,
                new BigDecimal("2499.90"),
                5,
                category
        );
    }

    public PurchaseOrder buildPurchaseOrder(){

        Supplier supplier = new Supplier(
                "SupplierTest",
                "12345678901234",
                "test@gmail.com",
                "929292922");

        return new PurchaseOrder(supplier);
    }
}