package com.ruanlopes.stockflow.purchase;

import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.product.Product;
import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import com.ruanlopes.stockflow.purchase.enums.PurchaseOrderStatus;
import com.ruanlopes.stockflow.supplier.Supplier;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class PurchaseOrderTest {

    @Test
    public void shouldStartAsDraft_whenSupplierIsActive() {

        Supplier supplier = buildSupplier();

        PurchaseOrder purchaseOrder = new PurchaseOrder(supplier);

        assertEquals(PurchaseOrderStatus.DRAFT, purchaseOrder.getStatus());
        assertEquals(supplier, purchaseOrder.getSupplier());
    }

    @Test
    public void shouldNotCreateOrder_whenSupplierIsInactive() {
        Supplier supplier = buildSupplier();
        supplier.deactivate();

        BusinessRuleException e =
                assertThrows(BusinessRuleException.class, () -> new PurchaseOrder(supplier));

        assertEquals(ErrorCode.SUPPLIER_INACTIVE, e.getCode());
    }

    @Test
    public void shouldCancel_whenOrderIsDraft() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());

        assertEquals(PurchaseOrderStatus.DRAFT, purchaseOrder.getStatus());

        purchaseOrder.cancel();

        assertEquals(PurchaseOrderStatus.CANCELED, purchaseOrder.getStatus());
    }


    @Test
    public void shouldPlaceAndReceive_whenTransitionsAreValid() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());

        assertEquals(PurchaseOrderStatus.DRAFT, purchaseOrder.getStatus());

        purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(1000.00));
        purchaseOrder.place();

        assertEquals(PurchaseOrderStatus.PLACED, purchaseOrder.getStatus());

        purchaseOrder.receive();

        assertEquals(PurchaseOrderStatus.RECEIVED, purchaseOrder.getStatus());
    }

    @Test
    public void shouldCancel_whenOrderIsPlaced() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());
        purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(1000.00));
        purchaseOrder.place();

        assertEquals(PurchaseOrderStatus.PLACED, purchaseOrder.getStatus());

        purchaseOrder.cancel();

        assertEquals(PurchaseOrderStatus.CANCELED, purchaseOrder.getStatus());
        assertNotNull(purchaseOrder.getPlacedAt());
    }

    @Test
    public void shouldNotPlace_whenOrderHasNoItems() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());

        BusinessRuleException e = assertThrows(BusinessRuleException.class, purchaseOrder::place);
        assertEquals(ErrorCode.ORDER_WITHOUT_ITEMS, e.getCode());
        assertEquals(PurchaseOrderStatus.DRAFT, purchaseOrder.getStatus());
        assertNull(purchaseOrder.getPlacedAt());
    }

    @Test
    public void shouldNotChangeStatus_whenOrderIsReceived() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());
        purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(1000.00));
        purchaseOrder.place();
        purchaseOrder.receive();

        assertEquals(PurchaseOrderStatus.RECEIVED, purchaseOrder.getStatus());

        BusinessRuleException e = assertThrows(BusinessRuleException.class, purchaseOrder::cancel);
        assertEquals(ErrorCode.INVALID_STATUS_TRANSITION, e.getCode());
        assertEquals(PurchaseOrderStatus.RECEIVED, purchaseOrder.getStatus());

        BusinessRuleException e1 = assertThrows(BusinessRuleException.class, purchaseOrder::place);
        assertEquals(ErrorCode.INVALID_STATUS_TRANSITION, e1.getCode());
        assertEquals(PurchaseOrderStatus.RECEIVED, purchaseOrder.getStatus());

        BusinessRuleException e2 = assertThrows(BusinessRuleException.class, purchaseOrder::receive);
        assertEquals(ErrorCode.INVALID_STATUS_TRANSITION, e2.getCode());
        assertEquals(PurchaseOrderStatus.RECEIVED, purchaseOrder.getStatus());
    }

    @Test
    public void shouldNotChangeStatus_whenOrderIsCanceled() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());
        purchaseOrder.cancel();

        assertEquals(PurchaseOrderStatus.CANCELED, purchaseOrder.getStatus());

        BusinessRuleException e = assertThrows(BusinessRuleException.class, purchaseOrder::place);
        assertEquals(PurchaseOrderStatus.CANCELED, purchaseOrder.getStatus());
        assertEquals(ErrorCode.INVALID_STATUS_TRANSITION, e.getCode());

        BusinessRuleException e1 = assertThrows(BusinessRuleException.class, purchaseOrder::receive);
        assertEquals(PurchaseOrderStatus.CANCELED, purchaseOrder.getStatus());
        assertEquals(ErrorCode.INVALID_STATUS_TRANSITION, e1.getCode());
    }

    @Test
    public void shouldSumItemSubtotals_whenCalculatingTotal() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());

        purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(1000.00));
        purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(1000.00));

        assertEquals(0, BigDecimal.valueOf(2000.00).compareTo(purchaseOrder.getTotal()));
    }

    @Test
    public void shouldNotAddItem_whenProductIsAlreadyInOrder() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());

        Product product = buildProduct();
        ReflectionTestUtils.setField(product, "id", 1L);


        purchaseOrder.addItem(product, 1, BigDecimal.valueOf(1000.00));

        BusinessRuleException e =
                assertThrows(BusinessRuleException.class,
                        () -> purchaseOrder.addItem(product, 1, BigDecimal.valueOf(1000.00)));

        assertEquals(ErrorCode.DUPLICATE_ORDER_ITEM, e.getCode());
        assertEquals(1, purchaseOrder.getItems().size());
    }

    @Test
    public void shouldNotAddItem_whenOrderIsNotDraft() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());
        purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(1000.00));

        purchaseOrder.place();
        BusinessRuleException e =
                assertThrows(BusinessRuleException.class,
                        () -> purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(1000.00)));

        assertEquals(ErrorCode.ORDER_NOT_EDITABLE, e.getCode());
        assertEquals(1, purchaseOrder.getItems().size());
    }

    @Test
    public void shouldAddItem_whenOrderIsDraft() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());
        purchaseOrder.addItem(buildProduct(), 10, BigDecimal.valueOf(1000.00));

        assertEquals(1, purchaseOrder.getItems().size());
        assertEquals(10, purchaseOrder.getItems().getFirst().getQuantity());
        assertEquals(0, BigDecimal.valueOf(1000.00)
                .compareTo(purchaseOrder.getItems().getFirst().getUnitCost()));

    }

    @Test
    public void shouldKeepPlacedAt_whenPlaceIsRejected() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());
        purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(1000.00));

        purchaseOrder.place();
        Instant placedAt = purchaseOrder.getPlacedAt();

        purchaseOrder.cancel();

        assertThrows(BusinessRuleException.class, purchaseOrder::place);

        assertEquals(placedAt, purchaseOrder.getPlacedAt());
    }

    @Test
    public void shouldNotAllowChangingItemsFromOutside() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());

        purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(1000.00));
        purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(1000.00));
        purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(1000.00));

        assertThrows(UnsupportedOperationException.class, () -> purchaseOrder.getItems().clear());
    }

    @Test
    public void shouldNotUpdateItem_whenItemIsNotInOrder() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());

        assertThrows(
                ResourceNotFoundException.class,
                () -> purchaseOrder.updateItem(1L, 1, BigDecimal.valueOf(100.00)));
    }

    @Test
    public void shouldNotUpdateItem_whenOrderIsNotDraft() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());
        purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(1000.00));

        purchaseOrder.place();

        BusinessRuleException e = assertThrows(
                BusinessRuleException.class,
                () -> purchaseOrder.updateItem(1L, 1, BigDecimal.valueOf(2200.00)));

        assertEquals(ErrorCode.ORDER_NOT_EDITABLE, e.getCode());
    }

    @Test
    public void shouldUpdateItem_whenOrderIsDraft() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());

        PurchaseOrderItem item = purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(1000.00));
        ReflectionTestUtils.setField(item, "id", 1L);

        purchaseOrder.updateItem(1L, 5, BigDecimal.valueOf(10.00));

        assertEquals(5, item.getQuantity());
        assertEquals(0, BigDecimal.valueOf(10.00).compareTo(item.getUnitCost()));
    }

    @Test
    public void shouldNotUpdateItem_whenValueIsInvalid() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());
        PurchaseOrderItem item = purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(200.00));
        ReflectionTestUtils.setField(item, "id", 1L);

        BusinessRuleException e =
                assertThrows(BusinessRuleException.class,
                        () -> purchaseOrder.updateItem(1L, 0, BigDecimal.valueOf(100.00)));

        assertEquals(ErrorCode.INVALID_QUANTITY, e.getCode());
        assertEquals(1, purchaseOrder.getItems().getFirst().getQuantity());
        assertEquals(0, BigDecimal.valueOf(200.00).compareTo(purchaseOrder.getItems().getFirst().getUnitCost()));
    }

    @Test
    public void shouldNotRemoveItem_whenItemIsNotInOrder() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());

        PurchaseOrderItem item = purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(1000.00));
        ReflectionTestUtils.setField(item, "id", 2L);

        assertThrows(
                ResourceNotFoundException.class,
                () -> purchaseOrder.removeItem(1L));
    }

    @Test
    public void shouldNotRemoveItem_whenOrderIsNotDraft() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());

        PurchaseOrderItem item = purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(1000.00));
        ReflectionTestUtils.setField(item, "id", 1L);

        purchaseOrder.place();

        BusinessRuleException e = assertThrows(
                BusinessRuleException.class,
                () -> purchaseOrder.removeItem(1L));

        assertEquals(ErrorCode.ORDER_NOT_EDITABLE, e.getCode());
        assertEquals(1, purchaseOrder.getItems().size());
    }

    @Test
    public void shouldRemoveItem_whenOrderIsDraft() {

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());

        PurchaseOrderItem item = purchaseOrder.addItem(buildProduct(), 1, BigDecimal.valueOf(1000.00));
        ReflectionTestUtils.setField(item, "id", 1L);

        assertEquals(1, purchaseOrder.getItems().size());

        purchaseOrder.removeItem(1L);

        assertEquals(0, purchaseOrder.getItems().size());
        assertTrue(purchaseOrder.getItems().isEmpty());
    }

    private Supplier buildSupplier() {
        return new Supplier(
                "Drink LTDA",
                "23456789012344",
                "drink@gmail.com",
                "3993939");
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
}