package com.ruanlopes.stockflow.purchase;

import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.purchase.enums.PurchaseOrderStatus;
import com.ruanlopes.stockflow.supplier.Supplier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
    public void shouldPlaceAndReceive_whenTransitionsAreValid(){

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());

        assertEquals(PurchaseOrderStatus.DRAFT, purchaseOrder.getStatus());

        purchaseOrder.place();

        assertEquals(PurchaseOrderStatus.PLACED, purchaseOrder.getStatus());

        purchaseOrder.receive();

        assertEquals(PurchaseOrderStatus.RECEIVED, purchaseOrder.getStatus());
    }

    @Test
    public void shouldCancel_whenOrderIsPlaced(){

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());
        purchaseOrder.place();

        assertEquals(PurchaseOrderStatus.PLACED, purchaseOrder.getStatus());

        purchaseOrder.cancel();

        assertEquals(PurchaseOrderStatus.CANCELED, purchaseOrder.getStatus());
    }

    @Test
    public void shouldNotChangeStatus_whenOrderIsReceived(){

        PurchaseOrder purchaseOrder = new PurchaseOrder(buildSupplier());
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
    public void shouldNotChangeStatus_whenOrderIsCanceled(){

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

    private Supplier buildSupplier(){
        return new Supplier(
                "Drink LTDA",
                "23456789012344",
                "drink@gmail.com",
                "3993939");
    }

}